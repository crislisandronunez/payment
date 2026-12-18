# Guía V1.2 — Dinero y registro contable

## Objetivo

Representar importes sin errores de redondeo y mantener una evidencia clara de cómo cambia cada saldo.

## Representación del dinero

Un importe siempre pertenece a una moneda. V1 usa una sola moneda, configurada para todo el sistema. En el dominio, el importe y su moneda se encapsulan en value objects inmutables propios de cada módulo; no existe un módulo monetario compartido:

| Módulo | Value object | Representa |
|---|---|---|
| Account | `MoneyAccount` | El saldo de la cuenta; reemplaza a `Balance`. |
| Transfer | `MoneyTransfer` | El importe y la moneda de la transferencia. |
| Ledger | `MoneyLedger` | El importe y la moneda de cada movimiento contable. |

Cada value object usa `BigDecimal` internamente con escala exacta de dos posiciones decimales, por ejemplo `new BigDecimal("1250.00")`, y el tipo de moneda definido por su propio módulo. Las integraciones entre módulos traducen esos valores mediante sus adaptadores. El formato de presentación no pertenece al value object.

No se deben representar importes financieros con tipos binarios de punto flotante como `float` o `double`: muchas fracciones decimales no tienen una representación binaria exacta y pueden producir resultados inesperados. `BigDecimal` permite operaciones decimales exactas, pero no define por sí solo la escala ni la política de redondeo. La escala de Playment V1 es siempre 2: se rechaza cualquier importe con más de dos posiciones decimales y no se redondea silenciosamente. Los valores creados desde texto deben construirse con cadenas decimales, no desde `double`.

En las interfaces JSON, los importes y saldos se transmiten como cadenas decimales canónicas con exactamente dos posiciones decimales, por ejemplo `"1250.00"` o `"0.00"`. Los adaptadores traducen entre ese contrato y los value objects del dominio. No se incluyen separadores de miles, signo positivo ni espacios; la parte entera no lleva ceros iniciales, salvo el cero. Se usa punto como separador decimal, independientemente de la configuración regional.

V1 configura una moneda y fija su escala del laboratorio en dos decimales. No se mezclan importes de monedas distintas ni se infiere la moneda a partir del formato numérico.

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

- que el importe sea positivo;
- que tenga como máximo dos posiciones decimales y pueda representarse exactamente con escala 2;
- que pertenezca a la moneda configurada;
- que el saldo resultante no sea negativo y respete la precisión y escala admitidas por el almacenamiento.

No se redondean silenciosamente importes inválidos. Un valor con más de dos posiciones decimales se rechaza; las operaciones y saldos se mantienen en escala 2.

## Errores frecuentes

- Usar `double` para representar saldos.
- Guardar un saldo sin poder explicar qué movimientos lo forman.
- Registrar solo el débito o solo el crédito.
- Permitir modificar o borrar movimientos ya contabilizados.
- Confundir una carga de prueba con un depósito real.
- Construir un `BigDecimal` desde un `double` o aplicar redondeo implícito.
- Ignorar la escala o la precisión propia de la moneda.
