# Guía V8.2 — Consultas, índices y cuellos de botella de base de datos

## Objetivo

Encontrar consultas costosas y optimizarlas con evidencia sin alterar el ledger ni duplicar fuentes de verdad.

## Consulta del saldo

El saldo oficial se deriva de movimientos contabilizados. Una consulta de saldo puede sumar los movimientos de una cuenta, pero su costo crece con el historial. Usa filtros por cuenta y los índices de V2; mide el plan de ejecución y el volumen real antes de cambiar el diseño.

La caché de V8 acelera el endpoint de lectura, pero las transferencias no pueden usarla para validar fondos. El flujo de transferencia continúa leyendo PostgreSQL bajo los locks de V4.

## Planes de ejecución e índices

Usa `EXPLAIN` y, en un entorno de prueba controlado, `EXPLAIN ANALYZE` para inspeccionar filas estimadas y reales, lecturas, joins y tiempo. No ejecutes mediciones destructivas sobre datos que no puedas restaurar.

Un índice debe corresponder a un patrón de consulta concreto. Los índices ocupan espacio y hacen más costosas inserciones y actualizaciones; agregar muchos puede empeorar la carga de escritura.

## Patrones a revisar

- consultas N+1 que hacen una consulta por cada fila;
- scans completos de tablas grandes;
- ordenar o agrupar más datos de los necesarios;
- seleccionar columnas que el consumidor no utiliza;
- paginación ausente en historiales y reportes;
- pool de conexiones demasiado pequeño o desproporcionado;
- transacciones largas que retienen locks y conexiones.

## Mantener corrección

No elimines movimientos para acelerar el saldo y no guardes un saldo autoritativo paralelo. Si una lectura materializada se propone en una versión futura, debe incluir un mecanismo de reconstrucción, comparación y reparación.

Las pruebas de rendimiento comparan los mismos resultados financieros antes y después; la velocidad no valida por sí sola la exactitud.
