# Guía V7.1 — Consistencia y límites distribuidos

## Objetivo

Reconocer qué garantías aplican dentro de Playment y cuáles no cruzan automáticamente la frontera hacia Kafka o el proveedor simulado.

## Límites de consistencia

- **PostgreSQL local:** una transacción ofrece atomicidad y aislamiento según su configuración.
- **Kafka:** entrega eventos de forma asíncrona según tópicos, particiones, offsets y deduplicación de V6.
- **Proveedor simulado:** mantiene su propio resultado para cada operación y no comparte el commit local de Playment.

No existe una transacción ACID única que incluya simultáneamente PostgreSQL, Kafka y el proveedor. Que una solicitud haya sido enviada no prueba que el proveedor la procesó; que haya ocurrido un timeout tampoco prueba que no lo hizo.

## Estado confirmado y estado desconocido

Conserva por separado:

- el último estado de pago confirmado por Playment;
- la operación externa en curso y su referencia;
- el resultado que conoce el proveedor;
- la necesidad de conciliación.

Ante una respuesta incierta, no inventes un estado de éxito o rechazo. Marca la operación desconocida, conserva el último estado confirmado y consulta el mismo identificador idempotente.

## Consistencia eventual

Después de confirmar un cambio local, el proveedor, Kafka, la bandeja de notificaciones y el lote de conciliación pueden reflejarlo en momentos diferentes. V7 hace visible ese intervalo mediante estados y referencias; no promete que todos los componentes estén sincronizados de inmediato.

La fuente de verdad depende del dato:

- Playment es autoridad sobre sus pagos, transferencias y casos locales.
- El proveedor simulado es autoridad sobre si procesó una operación externa.
- El informe final de liquidación es evidencia de las líneas que el proveedor declara liquidadas.

Los desacuerdos se investigan y concilian; no se resuelven adivinando cuál sistema “debe” tener razón.

## Idempotencia distribuida

La misma operación conserva su referencia idempotente externa, generada por Playment, a través de reintentos, consultas de estado y conciliación. Es distinta de la clave de solicitud del cliente. Una referencia externa nueva no es una solución a un resultado desconocido: podría crear un segundo cargo.

La inbox/outbox de V6 evita pérdidas y efectos duplicados en el flujo interno. No vuelve atómica la interacción externa.
