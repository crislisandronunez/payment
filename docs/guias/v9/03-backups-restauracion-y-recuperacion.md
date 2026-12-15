# Guía V9.3 — Backups, restauración y recuperación

## Objetivo

Demostrar que Playment puede recuperar datos persistentes dentro de objetivos definidos y volver a procesar dependencias derivadas sin corromper el estado financiero.

## RPO y RTO

- **RPO (Recovery Point Objective):** antigüedad máxima aceptable de los datos recuperados; V9 fija 5 minutos.
- **RTO (Recovery Time Objective):** tiempo máximo desde declarar el incidente hasta que la API central está validada y vuelve a aceptar operaciones persistentes; V9 fija 30 minutos.

Estos objetivos son metas del laboratorio y deben comprobarse con un simulacro cronometrado.

## Política de backup

- Backup completo PostgreSQL diario.
- Archivado de WAL continuo con `archive_timeout` de 1 minuto como máximo para iniciar el archivado de un segmento incompleto.
- Alerta si el retraso observable del archivado supera 2 minutos; el proceso de archivado debe recuperarse antes de que la antigüedad de los datos recuperables alcance el RPO de 5 minutos.
- Cifrado en tránsito y en reposo, almacenamiento fuera del host de base de datos y retención mínima de 7 días.
- Verificación automática de creación y checksum.
- Prueba de restauración cada release.

Un archivo creado pero nunca restaurado no demuestra que exista un backup utilizable.

## Procedimiento de restauración

1. Declarar el incidente y detener API, publicador outbox y consumidores.
2. Identificar el último backup y WAL disponibles; seleccionar un punto de recuperación y registrar la última transacción confirmada incluida y el RPO real.
3. Restaurar PostgreSQL en un entorno limpio.
4. Validar esquema, conteos, ledger, transferencias, pagos, referencias idempotentes, filas `IN_PROGRESS` de `payment_command_idempotency`, conciliación y filas de `consumer_delivery_attempts`.
5. Limpiar Redis; se reconstruye desde PostgreSQL y eventos de invalidación posteriores.
6. Revisar outbox, inbox y `consumer_delivery_attempts`. Tras restaurar PostgreSQL a un punto anterior, reposicionar cada consumer group al inicio del período retenido de los tópicos y reproducir los eventos retenidos. La inbox restaurada evita repetir efectos ya persistidos antes del punto de recuperación; eventos posteriores a ese punto vuelven a crear sus efectos. Para cada fila de `consumer_delivery_attempts`, usar `(consumer_group, source_topic, source_partition, source_offset)` para comprobar el evento de origen y su copia de DLQ: si el efecto ya figura en inbox, borrar el contador; si `dlq_published_at` está informado, verificar que la copia de DLQ exista y mantener la partición pausada hasta su reproceso controlado; si falta esa copia, limpiar la marca y conservar el contador para publicar la DLQ pendiente; si existe la copia pero falta la marca, restaurar la marca para evitar republicarla. No reiniciar todos los contadores durante la restauración. La retención de Kafka, incluidos los tópicos de DLQ, es de al menos 8 días, superior a la retención de backups.
7. Tratar cada comando `IN_PROGRESS` de `payment_command_idempotency` y cada operación local pendiente como resultado potencialmente desconocido. Consultar al Payment Simulator con la referencia externa ya persistida y resolver según V7 antes de reabrir comandos de pago afectados; no generar una referencia nueva ni liberar la operación en curso sin confirmar el resultado.
8. Reabrir primero lectura y luego operaciones, observando errores e invariantes.
9. Registrar el tiempo total hasta que se aceptan operaciones, el último dato confirmado recuperado y cualquier desviación del RPO/RTO.

Kafka no es backup del ledger. Redis es descartable. El estado del proveedor se verifica con su consulta/reportes simulados, no suponiendo que restaurar PostgreSQL revierte efectos externos.

## Pruebas de recuperación

Prueba restauración por pérdida total de base, recuperación a un instante anterior a una operación y recuperación con Kafka/Redis indisponibles. Valida las invariantes financieras, el reproceso de eventos retenidos y el RPO/RTO después de cada caso.

Nunca pruebes recuperación destructiva sobre la única copia de datos que necesites conservar.
