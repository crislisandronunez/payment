# Guía V8.3 — Caché y consistencia de lecturas

## Objetivo

Reducir el costo de consultas frecuentes con una caché que nunca decide una operación financiera.

## Estrategia cache-aside

V8 usa Redis con estrategia *cache-aside*:

1. Autorizar al cliente y validar que sea titular de la cuenta.
2. Consultar Redis por el resumen de saldo.
3. En caso de hit, comprobar que `asOf` no tenga más de 2 segundos; si venció, tratar la entrada como miss.
4. En caso de miss, calcular saldo desde el ledger en PostgreSQL y capturar `asOf` en el instante del snapshot usado por la consulta, no al finalizar el cálculo.
5. Guardar el resultado con vencimiento absoluto `asOf + 2 segundos` y devolverlo solo si todavía está vigente.

La caché almacena un valor derivado y descartable. PostgreSQL sigue siendo la fuente de verdad.

El TTL no se cuenta desde la escritura en Redis: una demora entre el snapshot, el cálculo y la escritura no debe extender la antigüedad permitida. Si el resultado ya venció al intentar guardarlo o entregarlo, se descarta y se vuelve a leer PostgreSQL. Cada hit vuelve a validar `asOf`; no se renueva el límite de antigüedad. Los nodos que comparan timestamps deben usar relojes UTC sincronizados.

## Invalidación

Después de una transferencia confirmada, el evento V6 `WalletTransferCompleted` permite invalidar las claves de las cuentas de origen y destino. La invalidación es eventual; el TTL limita la antigüedad aunque Kafka o el consumidor estén retrasados.

Un evento de invalidación duplicado es inocuo. Una invalidación retrasada puede eliminar una entrada recién recalculada, causando un miss, pero no debe crear datos incorrectos. Una escritura tardía de un cálculo iniciado antes de la transferencia tampoco puede ampliar su vencimiento: la edad se mide desde su `asOf`, no desde esa escritura. Un resultado leído justo antes de una transferencia puede seguir visible hasta el límite absoluto de dos segundos.

## Nunca usar caché para autorizar movimientos

El flujo de transferencia siempre:

- adquiere los locks de las cuentas según V4;
- calcula el saldo desde PostgreSQL dentro de la sección protegida;
- confirma débito y crédito de forma transaccional.

El saldo cacheado puede ser útil para una vista informativa, pero no representa disponibilidad garantizada para gastar.

## Indisponibilidad y límites

Si Redis falla, consulta PostgreSQL y mide el aumento de carga. Si Redis y PostgreSQL fallan, devuelve un error; no uses un valor vencido indefinidamente.

Limita la memoria del caché, conserva TTL, usa nombres de clave versionados y evita almacenar sesiones, tokens, credenciales o datos de instrumento de pago.

## Stampede y pruebas

Una expiración simultánea puede causar que muchos clientes recalculen el mismo saldo. Prueba agrupación de cargas por clave o TTL con jitter, manteniendo el origen de verdad en PostgreSQL.

Verifica:

- hit, miss y expiración;
- invalidación después de una transferencia;
- retraso o pérdida temporal del consumidor;
- caída de Redis y fallback a PostgreSQL;
- antigüedad máxima de respuesta desde `asOf`, incluso si la escritura en caché se retrasa;
- autorización antes de consultar un valor cacheado.
