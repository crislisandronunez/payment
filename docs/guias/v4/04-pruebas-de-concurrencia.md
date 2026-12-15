# Guía V4.4 — Pruebas de idempotencia y concurrencia

## Objetivo

Probar que solicitudes repetidas y solicitudes simultáneas preservan las reglas financieras bajo condiciones de intercalado realistas.

## Pruebas de idempotencia

- Misma clave y mismos datos, secuencialmente: respuesta original y un solo efecto.
- Misma clave y mismos datos, simultáneamente: una ejecución y respuestas equivalentes.
- Misma clave y datos distintos: conflicto sin segundo efecto.
- Resultado de negocio rechazado repetido: mismo rechazo; no se vuelve a evaluar como una instrucción nueva.
- Nueva clave después de un rechazo: se evalúa como nueva intención.
- Fallo antes del commit: no hay efecto ni resultado reservado; el reintento con la misma clave puede ejecutar.
- Respuesta perdida después del commit: reintentar la misma clave reproduce el resultado confirmado.

## Pruebas de concurrencia

Usa PostgreSQL real y coordinación explícita entre hilos o procesos de prueba. Las pausas fijas (`sleep`) no garantizan que las operaciones se solapen y suelen hacer pruebas inestables; usa barreras, latches o herramientas equivalentes.

Escenarios:

- dos transferencias distintas que compiten por un saldo insuficiente para ambas;
- dos transferencias que comparten cuentas en sentidos opuestos;
- dos transferencias sobre conjuntos de cuentas independientes;
- dos solicitudes simultáneas con la misma clave;
- una carga desde la fuente y una transferencia que compiten por la misma cuenta.

## Qué verificar

Después de cada escenario:

- ningún saldo es negativo;
- cada transferencia completada tiene exactamente un débito y un crédito equilibrados;
- una misma clave no produjo más de un resultado financiero;
- los saldos coinciden con el ledger;
- la suma total de fondos se conserva;
- rechazos y rollbacks no dejaron escrituras parciales.

No basta con que todas las solicitudes terminen sin excepción. Las aserciones deben comprobar el estado persistido final.
