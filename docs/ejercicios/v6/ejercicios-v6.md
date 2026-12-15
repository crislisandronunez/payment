# Ejercicios V6 — Eventos y mensajería

Estos ejercicios usan Kafka como broker, PostgreSQL como fuente de verdad y las operaciones síncronas de V5. El objetivo es que las notificaciones sean asíncronas sin hacer depender la respuesta financiera del broker.

## Documentos relacionados

- [Modelo de negocio V6 — Eventos y mensajería](../../modelo%20de%20negocio/v6-eventos-y-mensajeria.md)
- [V6.1 — Eventos y contratos](../../guias/v6/01-eventos-y-contratos.md)
- [V6.2 — Kafka, tópicos y consumidores](../../guias/v6/02-kafka-topicos-y-consumidores.md)
- [V6.3 — Outbox, inbox y entrega al menos una vez](../../guias/v6/03-outbox-inbox-y-entrega.md)
- [V6.4 — Reintentos, orden y mensajes fallidos](../../guias/v6/04-reintentos-orden-y-dlq.md)

## A. Eventos y contratos

### Ejercicio 1 — Comando o evento

Clasifica como comando o evento: solicitar transferencia, transferencia completada, capturar pago, pago capturado, solicitar reembolso y reembolso confirmado.

**Criterios de validación:** los comandos expresan intención; los eventos describen hechos confirmados en el pasado.

### Ejercicio 2 — Implementar los contratos de eventos

Implementa los sobres y payloads de `WalletTransferCompleted` y `PaymentStateChanged` tal como están fijados en la guía V6.1.

**Criterios de validación:** nombres, tipos y campos coinciden con la guía; en pagos se distinguen el importe original del pago y el importe de la operación que causó el cambio; dos reembolsos parciales sucesivos producen eventos distintos aunque ambos mantengan `PARTIALLY_REFUNDED`; los eventos pueden deduplicarse y ordenarse por agregado; no contienen contraseñas, correos, tokens ni datos de tarjeta.

### Ejercicio 3 — Cambios de esquema

Propón un cambio compatible y otro incompatible para un evento de pago.

**Criterios de validación:** el cambio incompatible requiere una versión nueva; no se serializan entidades internas completas.

### Ejercicio 4 — Eventos de rechazo

Decide qué eventos se publican cuando una transferencia se rechaza por saldo insuficiente y cuando un pago cambia a `DECLINED`.

**Criterios de validación:** no se publica una transferencia completada inexistente; el estado persistido del pago puede producir `PaymentStateChanged`.

## B. Outbox e inbox

### Ejercicio 5 — Escritura dual

Simula el flujo donde PostgreSQL confirma una transferencia pero Kafka no está disponible.

**Criterios de validación:** transferencia y outbox quedan confirmados; la respuesta financiera no cambia; el evento sigue pendiente para publicar.

### Ejercicio 6 — Fallo de transacción

Fuerza un fallo antes del commit financiero.

**Criterios de validación:** ni la transferencia ni el evento outbox quedan persistidos.

### Ejercicio 7 — Duplicado después de publicar

Simula que Kafka acepta un evento, pero Playment cae antes de marcarlo publicado; luego el publicador vuelve a enviarlo.

**Criterios de validación:** Kafka puede contener una entrega duplicada; el consumidor crea una sola notificación por evento y destinatario.

### Ejercicio 8 — Crash del consumidor

Haz que el consumidor guarde su notificación y caiga antes de confirmar el offset; procesa de nuevo el evento.

**Criterios de validación:** el inbox detecta el `eventId` existente y no duplica el efecto.

### Ejercicio 9 — Error antes del commit local

Fuerza un error al guardar la notificación después de insertar la fila inbox, antes del commit.

**Criterios de validación:** se revierten inbox y notificación juntos; un reintento puede procesar el evento.

## C. Kafka y orden

### Ejercicio 10 — Claves y particiones

Asigna claves a varios eventos de dos pagos y una transferencia. Explica qué orden puede garantizar Kafka.

**Criterios de validación:** los eventos del mismo pago comparten clave y partición; no se afirma un orden global entre pagos diferentes.

### Ejercicio 11 — Consumer groups

Compara dos instancias del grupo de notificaciones con dos grupos distintos que leen el mismo tópico para propósitos independientes.

**Criterios de validación:** las instancias del mismo grupo se reparten las particiones; cada grupo independiente recibe su propia secuencia lógica, sin agregar otra capacidad al modelo de negocio V6.

### Ejercicio 12 — Versión fuera de secuencia

Entrega a un consumidor la versión 3 de un pago antes de la versión 2.

**Criterios de validación:** detecta el salto mediante `aggregateVersion` y no aplica el estado posterior de forma que oculte el evento faltante.

## D. Reintentos y fallos

### Ejercicio 13 — Broker no disponible

Interrumpe Kafka y confirma transferencias y cambios de pago durante la interrupción. Luego restablece el broker.

**Criterios de validación:** las operaciones financieras confirmadas no se revierten; el outbox se drena sin perder eventos.

### Ejercicio 14 — Mensaje venenoso

Haz que un evento falle repetidamente en el consumidor.

**Criterios de validación:** tras cinco intentos se publica una copia diagnóstica en la DLQ con el `eventId` y la ubicación del mensaje origen; el contador sobrevive a reinicios o reasignaciones; no contiene secretos; el offset de origen no se confirma y su partición queda pausada.

### Ejercicio 15 — Reproceso de DLQ

Corrige la causa de un evento que llegó a la DLQ, reanuda su partición y deja que Kafka vuelva a entregar el evento desde el offset original.

**Criterios de validación:** la partición permanece pausada hasta corregir la causa y reiniciar de forma controlada el contador; otras particiones siguen avanzando; el offset solo se confirma después del efecto local; la inbox evita duplicar la notificación y el orden del agregado se conserva.

## E. Prueba integradora

### Ejercicio 16 — Operación financiera desacoplada

Completa una transferencia V4 y un pago V5 con Kafka detenido. Luego inicia el broker y procesa las notificaciones.

**Criterios de validación:** cada operación financiera confirma según su propio contrato; los eventos se publican desde outbox; las notificaciones eventualmente aparecen una vez; el saldo y el estado de pago no dependen de la entrega.

## Autoevaluación

Antes de avanzar a V7, deberías poder explicar:

- por qué se usa outbox en lugar de publicar directamente después del commit;
- por qué Kafka puede entregar el mismo evento más de una vez;
- cómo inbox y claves de evento hacen inocuo el reproceso;
- por qué se confirma el offset después del commit local;
- qué orden puede garantizar una partición y qué orden no;
- por qué una falla de notificación no debe revertir una transferencia ya confirmada.
