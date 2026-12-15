# Guía V8.4 — Memoria, JVM y procesamiento acotado

## Objetivo

Evitar que carga, historiales y reportes hagan crecer el uso de memoria sin límites o generen pausas de GC que degraden la latencia.

## Métricas de memoria

Observa heap usado, tamaño del heap, pausas y frecuencia de GC, asignaciones, memoria fuera del heap y uso de memoria del proceso. Un heap que crece durante una prueba puede indicar cachés sin límite, colecciones retenidas o carga completa de resultados.

El uso de memoria debe medirse durante la carga sostenida y después de terminarla; una sola lectura no muestra acumulación.

## Procesamiento acotado

- Pagina historiales y reportes.
- Procesa resultados grandes por lotes o en streaming.
- Libera recursos y cursores cuando termina cada lote.
- Evita mantener en memoria a la vez todo el ledger, una exportación o todas las respuestas del proveedor.
- Limita buffers, colas y concurrencia; una cola sin límite solo convierte carga en consumo de memoria.

## GC y asignaciones

Perfila antes de cambiar el recolector o ajustar el heap. Muchas asignaciones temporales, serialización repetida o copias de listas pueden aumentar CPU y pausas. Optimiza la causa observada y repite el mismo perfil de carga.

No reduzcas precisión financiera ni elimines validaciones para ahorrar memoria.

## Relación con latencia y throughput

La presión de memoria puede aumentar pausas de GC y elevar p95/p99 aun cuando el promedio parezca aceptable. Registra simultáneamente latencia, throughput, heap, GC y tamaño de respuestas para establecer una causa.

## Errores frecuentes

- Cargar todos los movimientos para calcular un reporte.
- Guardar objetos sin límite en caché local.
- Aumentar el heap sin medir retención.
- Confundir memoria libre del sistema con memoria disponible dentro del límite del proceso.
- Optimizar microdetalles sin un perfil que muestre que son el cuello de botella.
