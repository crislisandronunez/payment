# Guía V8.1 — Medición y pruebas de carga

## Objetivo

Medir el comportamiento del servicio bajo una carga repetible y encontrar cuellos de botella antes de cambiar la arquitectura.

## Perfil de prueba

Usa el perfil normativo de comparación: 10 000 cuentas, 1 000 000 de movimientos, 50 clientes virtuales, 100 solicitudes por segundo, 80 % de consultas de saldo y 20 % de transferencias válidas, 1 minuto de calentamiento y 5 minutos medidos. Cada cliente consulta repetidamente su propia cuenta; las transferencias usan cuentas de un conjunto fijo con fondos suficientes y una semilla reproducible.

Los objetivos son p95 ≤ 200 ms y p99 ≤ 500 ms para consultas de saldo, p95 ≤ 500 ms y p99 ≤ 1 s para transferencias, y menos de 1 % de errores técnicos. Los rechazos de negocio esperados se informan aparte. Estos límites comparan ejecuciones en el mismo entorno educativo y no son un SLO de producción.

La tasa de aciertos se calcula en la corrida con caché habilitada como `hits / (hits + misses + fallbacks)` sobre todas las consultas de saldo elegibles para caché, después del calentamiento. Un miss incluye una clave ausente o vencida; un fallback es una lectura que evitó Redis por indisponibilidad de la caché y cuenta como no-hit. Los fallbacks también se registran por separado. Se excluyen las transferencias, que nunca usan la caché. La corrida baseline sin caché no se evalúa con este objetivo. El objetivo es al menos 80 % en esa población.

Registra CPU, memoria, versión del runtime, base relacional, tecnología y configuración de caché, broker y parámetros de pool. Comparar resultados solo tiene sentido si el entorno y los datos son equivalentes.

## Métricas esenciales

- **Latencia:** p50, p95 y p99 por operación; reporta el promedio solo como dato complementario.
- **Throughput:** solicitudes completadas por segundo.
- **Errores:** fallos técnicos separados de rechazos válidos de negocio.
- **Saturación:** CPU, heap, pausas de GC, conexiones, hilos, colas, disco y broker.
- **Corrección:** invariantes financieras, idempotencia y ausencia de efectos duplicados.

Una latencia promedio baja puede ocultar un p99 muy alto. Una tasa de errores baja tampoco significa éxito si hay saldos incorrectos.

## Baseline y experimentación

1. Ejecuta la misma carga sin caché y guarda los resultados.
2. Cambia una sola variable (índice, consulta, caché o tamaño de pool).
3. Repite el calentamiento y la medición.
4. Compara percentiles, throughput, errores y consumo de recursos.
5. Rechaza una optimización que mejore latencia a costa de romper reglas financieras.

No uses datos aleatorios distintos en cada corrida si eso cambia la localidad de caché o el patrón de consultas. Usa una semilla y distribución reproducibles.

## Identificar el cuello de botella

Una solicitud puede esperar en la aplicación, una conexión, PostgreSQL, Redis, Kafka o el proveedor simulado. Mide los tramos por separado para no atribuir al componente equivocado el tiempo total.

Si CPU está ociosa y la latencia sube, puede haber espera de I/O, locks o pool agotado. Si CPU o GC se saturan, inspecciona asignaciones, serialización y trabajo de CPU. Evita aumentar recursos sin saber qué límite estás alcanzando.

## Resultados

Guarda configuración de carga, versión de código, dataset, hardware y métricas resumen. V9 ampliará esto a observabilidad continua, alertas y objetivos operativos.
