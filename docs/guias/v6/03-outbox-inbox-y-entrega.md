# Guía V6.3 — Outbox, inbox y entrega al menos una vez

## Objetivo

Evitar que una operación confirmada quede sin evento y que la repetición de un mensaje duplique el efecto de un consumidor.

## El problema de publicar después del commit

Si Playment confirma una transferencia en PostgreSQL y el proceso cae antes de publicar en Kafka, la transferencia existe pero el consumidor nunca se entera. Si publica primero y después falla la transacción financiera, el evento anunciaría algo que no ocurrió.

PostgreSQL y Kafka no comparten una transacción ACID local. V6 resuelve la escritura dual con el patrón outbox.

## Transactional outbox

1. En una transacción PostgreSQL, Playment confirma el cambio financiero e inserta el evento en una tabla outbox.
2. Un publicador busca eventos pendientes y los envía a Kafka.
3. Cuando Kafka confirma la recepción, el publicador marca el registro outbox como publicado.
4. Si el envío falla, la fila sigue pendiente para reintento.

El cambio de negocio y el evento de outbox se confirman juntos. El publicador puede enviar el mismo evento más de una vez si cae después de que Kafka lo aceptó y antes de marcarlo como publicado; ese comportamiento es esperado.

## Inbox e idempotencia del consumidor

Antes de aplicar el efecto, el consumidor registra `(consumerName, eventId)` en una tabla inbox con una restricción de unicidad. En la misma transacción local crea la notificación.

- Si el `eventId` ya está registrado, no repite el efecto y puede confirmar el offset.
- Si falla la transacción local, no queda ni inbox ni notificación y el mensaje puede volver a procesarse.
- El offset se confirma después del commit local.

La unicidad de la inbox hace idempotente al consumidor aunque el broker entregue al menos una vez.

## No prometer exactamente una vez

La entrega exactamente una vez entre una base de datos, Kafka y una tabla de consumidor no surge por habilitar una opción del broker. V6 combina:

- escritura atómica en PostgreSQL mediante outbox;
- entrega al menos una vez;
- consumidores idempotentes mediante inbox;
- efectos de negocio sin duplicación observable.

Esto ofrece un resultado de negocio seguro ante duplicados, no una entrega física única del mensaje.
