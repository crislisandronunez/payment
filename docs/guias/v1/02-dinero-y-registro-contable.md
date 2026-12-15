# Guía V1.2 — Dinero y registro contable

## Objetivo

Representar importes sin errores de redondeo y mantener una evidencia clara de cómo cambia cada saldo.

## Representación del dinero

Un importe siempre pertenece a una moneda. V1 usa una sola moneda, configurada para todo el sistema, y expresa los importes en sus unidades menores (por ejemplo, centavos si esa moneda los utiliza).

No se deben representar importes financieros con tipos binarios de punto flotante como `float` o `double`: muchas fracciones decimales no tienen una representación binaria exacta y pueden producir resultados inesperados. V1 representa las unidades menores con un entero positivo de hasta `9 223 372 036 854 775 807` inclusive, el máximo de un entero con signo de 64 bits. El saldo de cada cuenta debe permanecer entre cero y ese mismo máximo. Un importe o saldo que exceda el límite se rechaza sin cambios parciales.

En las interfaces JSON, `amountMinor` y `balanceMinor` se transmiten como cadenas decimales para evitar pérdida de precisión en clientes que no representan exactamente enteros de 64 bits. No se incluyen separadores, signo positivo, espacios ni ceros iniciales; el cero se representa como `"0"`.

La moneda y su escala deben conocerse explícitamente. No se debe asumir que todas las monedas tienen dos decimales ni mezclar importes de monedas distintas.

## Transferencia y movimientos

Una transferencia completada genera exactamente dos movimientos:

- un débito en la cuenta de origen;
- un crédito por el mismo importe en la cuenta de destino.

Para razonar sobre conservación, se puede tratar el débito como valor negativo y el crédito como valor positivo. La suma de ambos es cero. La fuente simulada también entrega fondos mediante un par de movimientos, por lo que la carga inicial queda registrada y la suma total de los saldos se conserva.

La transferencia describe la intención y el resultado del negocio; los movimientos son el registro contable de sus efectos. Un rechazo no produce ninguno. Un movimiento contabilizado es inmutable: una corrección futura se representaría con nuevos movimientos compensatorios, no borrando el historial.

## Saldo

El saldo definido por el modelo es la suma de los movimientos contabilizados de la cuenta. Es la fuente de verdad del dominio. Una implementación puede mantener un saldo calculado o materializado por rendimiento en una versión futura, pero ese valor debe seguir siendo coherente con el registro.

## Validaciones numéricas

Antes de aceptar un importe, comprobar:

- que sea un número entero de unidades menores;
- que sea mayor que cero;
- que no exceda `9 223 372 036 854 775 807`;
- que pertenezca a la moneda configurada;
- que no haya desbordamiento al calcular el nuevo saldo.

No se redondean silenciosamente importes inválidos. Si una entrada contiene más precisión de la permitida, se rechaza.

## Errores frecuentes

- Usar `double` para representar saldos.
- Guardar un saldo sin poder explicar qué movimientos lo forman.
- Registrar solo el débito o solo el crédito.
- Permitir modificar o borrar movimientos ya contabilizados.
- Confundir una carga de prueba con un depósito real.
- Ignorar desbordamientos o la precisión propia de la moneda.
