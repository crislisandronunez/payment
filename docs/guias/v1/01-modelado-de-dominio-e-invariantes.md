# Guía V1.1 — Modelado de dominio e invariantes

## Objetivo

Aprender a describir el problema financiero en términos del negocio antes de elegir clases, tablas, endpoints o frameworks. En Playment V1, el problema es mover fondos simulados entre cuentas sin crear, perder ni dejar desparejados movimientos contables.

## Vocabulario del dominio

- **Cliente:** propietario de una billetera.
- **Cuenta de billetera:** mantiene los movimientos asociados a un cliente en la moneda única de V1.
- **Transferencia:** instrucción aceptada o rechazada para mover un importe.
- **Movimiento contable:** débito o crédito que evidencia un cambio de saldo.
- **Fuente de fondos simulada:** cuenta del sistema que entrega el saldo inicial de prueba.
- **Saldo:** resultado de sumar los movimientos contabilizados de una cuenta.

Usar estas palabras de forma consistente evita confundir una transferencia (la operación de negocio) con sus dos movimientos contables (el registro de sus efectos).

## Reglas e invariantes

Una **regla de negocio** define cuándo se permite una acción. Por ejemplo, el origen debe tener fondos suficientes.

Una **invariante** debe seguir siendo cierta antes y después de toda operación válida. En V1:

- el saldo de ninguna cuenta puede ser negativo;
- cada transferencia completada tiene un débito y un crédito por el mismo importe;
- ambos movimientos se registran juntos;
- los movimientos contabilizados no se editan ni eliminan.

Las reglas dicen qué debe cumplirse; todavía no dictan si se implementará con una transacción SQL, un bloqueo o una estructura de datos. Esas decisiones pertenecen a guías técnicas posteriores.

## Modelar resultados

Una solicitud puede ser rechazada por importe inválido, cuentas inexistentes o iguales, falta de propiedad o saldo insuficiente. El rechazo no es una transferencia completada y no genera movimientos contables.

Una transferencia válida queda completada inmediatamente en V1. No hay estados `pendiente`, `autorizada` o `reembolsada`; se introducirán cuando el dominio incorpore pagos con proveedor simulado.

## Límite del dominio

V1 solo mueve fondos dentro de Playment. La fuente simulada se usa al preparar escenarios de prueba, no representa depósitos de clientes ni una integración externa. Autenticación técnica, pagos externos, reembolsos, idempotencia y procesamiento asíncrono quedan fuera de esta versión.

## Cómo aplicar esta guía

Antes de desarrollar una operación:

1. Identificar quién la solicita y sobre qué cuenta.
2. Escribir sus precondiciones y resultado esperado.
3. Enumerar las invariantes que debe preservar.
4. Definir qué ocurre cuando falla cada precondición.
5. Confirmar que el flujo no añade capacidades fuera del alcance de V1.
