# Guía V7.2 — Sagas y compensaciones

## Objetivo

Coordinar un flujo financiero que combina varias transacciones locales y llamadas a un proveedor sin mantener una transacción SQL abierta durante toda la operación.

## Orquestación

El checkout de V7 conserva un registro de workflow y ejecuta pasos:

1. persistir la intención de pago;
2. solicitar autorización;
3. registrar el resultado confirmado;
4. solicitar captura;
5. registrar captura o iniciar compensación segura.

Cada paso externo ocurre fuera de una transacción PostgreSQL abierta. El resultado se persiste en una transacción local corta antes de avanzar.

## Compensar no es hacer rollback

Una transacción local puede revertirse antes de su commit. Una acción externa confirmada no se borra con un rollback local:

- si una autorización está confirmada y la captura falla definitivamente sin efecto, un `VOID` puede compensar la reserva;
- si la captura está confirmada, un reembolso es una nueva operación financiera, no una reversión técnica;
- si el resultado de captura es desconocido, no se debe enviar void ni reembolso hasta conocer el resultado.

La compensación también puede fallar. En ese caso el workflow queda explícitamente pendiente de recuperación/conciliación y conserva todos los pasos anteriores.

## Persistir progreso

Guarda workflow, pasos, referencias externas, claves idempotentes, intentos y resultados. Al reiniciar el servicio, el workflow puede reanudarse consultando qué paso quedó confirmado, fallido sin efecto o desconocido.

Cada paso es idempotente. Reanudar un workflow no repite sus efectos confirmados.

## Casos de decisión

- **Rechazo de autorización:** termina como rechazo; no se captura.
- **Autorización confirmada y captura confirmada:** termina como pago capturado.
- **Autorización confirmada y captura definitivamente no procesada:** se intenta void como compensación.
- **Captura desconocida:** workflow en conciliación; consultar proveedor antes de seguir.
- **Void desconocido:** no afirmar compensación; mantener la operación en conciliación.

La saga mantiene coherencia eventual mediante pasos explícitos; no crea una transacción distribuida.
