# Guía V6.2 — Kafka, tópicos y consumidores

## Objetivo

Usar Kafka como broker de eventos para desacoplar la confirmación financiera de tareas secundarias y permitir que consumidores independientes procesen los hechos.

## Conceptos

- **Tópico:** flujo nombrado de eventos.
- **Partición:** segmento ordenado dentro de un tópico; Kafka preserva el orden dentro de una partición.
- **Clave de mensaje:** determina la partición de un evento.
- **Consumer group:** conjunto de consumidores que comparte el trabajo de un tópico; cada partición se procesa por un consumidor del grupo a la vez.
- **Offset:** posición del consumidor dentro de una partición.

V6 usa un tópico de eventos de Playment. Para conservar el orden por pago, los eventos de ese pago usan `paymentId` como clave; para una transferencia, se usa `transferId`. El orden global entre agregados distintos no está garantizado ni se necesita.

La retención de los tópicos de eventos y de DLQ es de al menos 8 días, para que V9 pueda reconstruir los efectos de consumidores y consultar la evidencia de fallos después de restaurar PostgreSQL dentro de la retención de backups. Kafka no sustituye al outbox ni al backup financiero.

## Orden por agregado

Kafka no ordena eventos entre particiones. La misma clave mantiene los eventos de un agregado en una partición; el productor debe respetar `aggregateVersion` al publicarlos. El consumidor puede verificar esa versión para detectar duplicados o eventos fuera de secuencia.

Agregar particiones puede cambiar la asignación de claves. No cambies el particionado ignorando el efecto sobre orden y procesamiento durante una migración.

## Consumer groups

Cada propósito tiene su propio grupo. Por ejemplo, la bandeja de notificaciones consume los eventos una vez para su grupo, y un futuro consumidor de reportes podría procesarlos independientemente en otro grupo.

Escalar consumidores dentro del mismo grupo distribuye particiones; consumidores distintos no procesan la misma partición simultáneamente dentro de ese grupo. Tener un consumidor por evento o iniciar un hilo sin controlar offsets no reemplaza el modelo de grupos.

## Confirmar offsets

El consumidor confirma el offset después de guardar el resultado local. Si guarda el efecto y cae antes de confirmar el offset, Kafka vuelve a entregar el evento; el inbox hace que el segundo procesamiento sea inocuo.

Confirmar el offset antes de guardar el efecto puede perder la notificación si el proceso cae en medio. Por eso V6 prioriza no perder el efecto y tolera entregas repetidas.

## Fuente de verdad

Kafka distribuye eventos y retiene mensajes según su configuración; PostgreSQL sigue siendo la fuente de verdad de transferencias y pagos. V6 no reconstruye saldos desde Kafka ni permite que un evento publique por sí solo un movimiento financiero.
