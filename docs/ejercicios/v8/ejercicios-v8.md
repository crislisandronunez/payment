# Ejercicios V8 — Rendimiento, caché y cuellos de botella

Estos ejercicios usan los flujos V1–V7 y el perfil de carga fijado en el modelo V8. Las transferencias deben mantener todas sus invariantes mientras se mide el rendimiento.

## Documentos relacionados

- [Modelo de negocio V8 — Rendimiento, caché y cuellos de botella](../../modelo%20de%20negocio/v8-rendimiento-cache-y-cuello-de-botella.md)
- [V8.1 — Medición y pruebas de carga](../../guias/v8/01-medicion-y-pruebas-de-carga.md)
- [V8.2 — Consultas, índices y cuellos de botella de base de datos](../../guias/v8/02-consultas-indices-y-cuello-de-base-de-datos.md)
- [V8.3 — Caché y consistencia de lecturas](../../guias/v8/03-cache-y-consistencia-de-lecturas.md)
- [V8.4 — Memoria, JVM y procesamiento acotado](../../guias/v8/04-memoria-jvm-y-procesamiento.md)

## A. Medición

### Ejercicio 1 — Plan de benchmark

Prepara el dataset y la carga definidos en la guía V8.1: 10 000 cuentas, 1 000 000 de movimientos, 50 clientes virtuales, 100 solicitudes por segundo y mezcla 80/20.

**Criterios de validación:** se usan 1 minuto de calentamiento y 5 de medición; cada cliente consulta repetidamente su propia cuenta; las transferencias usan una semilla reproducible y fondos suficientes; se registra hardware y configuración.

### Ejercicio 2 — Baseline sin caché

Ejecuta el perfil sin Redis y registra p50, p95, p99, throughput, errores, CPU, memoria y pool de conexiones.

**Criterios de validación:** lecturas y transferencias se miden por separado; los rechazos válidos no cuentan como errores técnicos.

### Ejercicio 3 — Comparar percentiles

Analiza un resultado con buen promedio pero p99 elevado.

**Criterios de validación:** identifica que el promedio oculta solicitudes lentas; propone medir dependencias por tramo antes de optimizar.

## B. Base de datos y cuellos de botella

### Ejercicio 4 — Plan de consulta del saldo

Inspecciona el plan de la consulta que calcula el saldo desde el ledger para una cuenta con historial grande.

**Criterios de validación:** identifica filas examinadas y uso de índices; no cambia el modelo financiero para acelerar la consulta.

### Ejercicio 5 — Índice justificado

Propón un índice para una consulta documentada de saldo o historial y vuelve a medir con el mismo dataset.

**Criterios de validación:** muestra la mejora o explica por qué no ayudó; considera el costo sobre escrituras.

### Ejercicio 6 — Detectar N+1

Genera un reporte de pagos o movimientos de varios clientes y cuenta las consultas ejecutadas.

**Criterios de validación:** detecta consultas repetidas por entidad y compara una alternativa por lotes sin cambiar resultados.

### Ejercicio 7 — Pool saturado

Reduce el pool de conexiones y aumenta la concurrencia hasta observar espera por conexión.

**Criterios de validación:** mide latencia y saturación del pool; no responde éxito mientras una transferencia espera o falla.

## C. Caché

### Ejercicio 8 — Cache-aside y vencimiento absoluto

Implementa la ruta de lectura con hit, miss y vencimiento absoluto de `asOf + 2 segundos`. Simula una demora entre la lectura del ledger y la escritura en caché.

**Criterios de validación:** en miss el saldo proviene del ledger; cada respuesta incluye `asOf`; un resultado vencido no se escribe ni se devuelve; el TTL restante nunca reinicia el límite de antigüedad.

### Ejercicio 9 — Validación financiera sin caché

Llena la caché con saldo 1 000 y ejecuta transferencias que cambian el saldo antes de que expire.

**Criterios de validación:** las transferencias validan saldo desde PostgreSQL y los locks de V4, no desde Redis.

### Ejercicio 10 — Invalidación eventual

Retrasa el consumidor del evento `WalletTransferCompleted` y consulta el saldo antes y después del TTL.

**Criterios de validación:** la respuesta informa `asOf`; el valor no se sirve como más antiguo que 2 segundos desde el cálculo, incluso si la invalidación o la escritura de caché se retrasan; al expirar se recalcula desde PostgreSQL.

### Ejercicio 11 — Caída de Redis

Detén Redis y repite consultas de saldo.

**Criterios de validación:** se usa PostgreSQL como fallback; no se devuelve un saldo ficticio ni se cambia la regla de transferencia.

### Ejercicio 12 — Cache stampede

Expira al mismo tiempo una clave de alta demanda y genera consultas concurrentes.

**Criterios de validación:** compara carga de base con y sin agrupación de misses; la mitigación no amplía la antigüedad permitida ni cambia el saldo.

### Ejercicio 13 — Autorización y caché

Un usuario autenticado solicita una clave de saldo de otra cuenta.

**Criterios de validación:** la autorización se verifica antes de devolver un hit; no se filtra el valor por conocer la clave.

## D. Memoria y carga sostenida

### Ejercicio 14 — Reporte en streaming

Procesa un reporte grande de conciliación de V7 en memoria completa y luego por páginas o streaming.

**Criterios de validación:** ambas ejecuciones producen el mismo reporte; la segunda mantiene memoria acotada.

### Ejercicio 15 — Perfil de heap

Ejecuta una carga sostenida y observa heap, asignaciones y pausas de GC antes y después de terminarla.

**Criterios de validación:** identifica crecimiento retenido o pausas correlacionadas con p95/p99 y apoya la conclusión con medidas.

## E. Prueba integradora

### Ejercicio 16 — Optimizar sin romper el negocio

Compara el baseline con una versión que use Redis, consulta optimizada y procesamiento paginado. Ejecuta el perfil completo.

**Criterios de validación:** consulta de saldo p95 ≤ 200 ms y p99 ≤ 500 ms; transferencia p95 ≤ 500 ms y p99 ≤ 1 s; caché ≥80 % de aciertos sobre todas las consultas de saldo elegibles, incluyendo fallbacks como no-hit, después del calentamiento; fallbacks reportados por separado; errores técnicos <1 %; cero violaciones financieras. Si no se alcanza un objetivo, documenta el cuello de botella con evidencia.

## Autoevaluación

Antes de avanzar a V9, deberías poder explicar:

- por qué medir p95/p99 además del promedio;
- cómo distinguir un cuello de base de datos de uno de CPU, pool, caché o memoria;
- por qué el saldo cacheado solo sirve para lectura informativa;
- cómo se mantiene acotada la antigüedad de un valor cacheado;
- por qué optimizar requiere una carga reproducible y un baseline;
- cómo validar que el rendimiento no degradó la corrección financiera.
