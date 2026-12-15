# Guía V6.4 — Reintentos, orden y mensajes fallidos

## Objetivo

Definir qué sucede cuando Kafka, el publicador o el consumidor no pueden procesar un evento.

## Publicación desde outbox

Si Kafka no está disponible, la operación financiera ya confirmada permanece válida y el registro outbox queda pendiente. El publicador reintenta con espera creciente y un intervalo máximo; no descarta el evento por un fallo temporal del broker.

Si Kafka aceptó el mensaje pero Playment no pudo marcarlo publicado, el publicador puede volver a enviarlo. Consumidores deben tolerar ese duplicado.

## Reintentos del consumidor

Un error temporal del consumidor no confirma el offset. El mensaje se vuelve a intentar con espera creciente. Limita cada ciclo de reproceso a cinco intentos y conserva el contador entre reinicios y reasignaciones de partición en una tabla PostgreSQL `consumer_delivery_attempts`, con clave primaria `(consumer_group, source_topic, source_partition, source_offset)` y columnas `event_id UUID`, `attempt_count SMALLINT` (de 1 a 5), `dlq_published_at TIMESTAMPTZ` nullable y `updated_at TIMESTAMPTZ`.

Antes de ejecutar el efecto, el consumidor incrementa y confirma el contador en una transacción corta. Si el efecto falla, el contador permanece. Si el evento ya figura en la inbox, no incrementa el contador y confirma el offset como duplicado inocuo. Al guardar correctamente la inbox y la notificación, elimina el contador en la misma transacción local; luego confirma el offset.

Al quinto fallo, publica en la DLQ una copia diagnóstica con `consumerGroup`, `eventId`, `sourceTopic`, `sourcePartition`, `sourceOffset`, `attempts` (cinco), `errorCode` y el evento original. No incluyas stack traces ni datos sensibles. Tras recibir confirmación de Kafka, registra `dlq_published_at`, no confirmes el offset de origen y pausa esa partición. Si hay una caída entre publicar y registrar la confirmación, puede aparecer otra copia; se reconocen por `(consumerGroup, sourceTopic, sourcePartition, sourceOffset)` y no se tratan como nuevos eventos de negocio. Si el estado persistido indica que la DLQ ya recibió el mensaje, una reasignación vuelve a pausar la partición sin consumir otro intento ni republicar.

Si una caída ocurre después de persistir el quinto intento pero antes de publicar en DLQ, la siguiente asignación no ejecuta un sexto intento: publica la copia diagnóstica pendiente y pausa la partición.

Después de corregir la causa, una acción operativa controlada borra el registro de intentos para esa ubicación y reanuda la partición; Kafka vuelve a entregar el evento original desde el mismo offset y comienza un nuevo ciclo de hasta cinco intentos. La copia de DLQ se conserva como evidencia. El offset solo avanza después del efecto local o de comprobar en la inbox que ese efecto ya existe.

## Orden y fallos

Los eventos de un mismo agregado comparten clave de partición. Si un evento falla cinco veces, pausar la partición retiene todos sus eventos posteriores, incluidos los de otros agregados que hayan caído en esa partición. Esta pausa deliberada preserva el orden y evita un sistema de almacenamiento paralelo para eventos aparcados.

Las demás particiones del grupo pueden continuar procesándose. No se asume orden global ni se promete que otros agregados de la misma partición avancen mientras el evento fallido está pendiente.

## Límites

V6 maneja reintentos acotados del mensajero y fallos del consumidor. No implementa circuit breaker, coordinación distribuida de reintentos ni reparación de resultados inciertos del proveedor de pagos. Esos temas corresponden a V7.
