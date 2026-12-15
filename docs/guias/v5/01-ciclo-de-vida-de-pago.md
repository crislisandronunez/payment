# Guía V5.1 — Ciclo de vida de un pago

## Objetivo

Entender las etapas de un pago y por qué autorización, captura, cancelación y reembolso son operaciones distintas.

## Autorización y captura

- **Autorización:** el proveedor comprueba la instrucción y reserva el importe. Una autorización no significa que el pago ya haya sido capturado.
- **Captura:** confirma el cobro del importe autorizado. En V5 la captura es total; no se permiten capturas parciales.
- **Cancelación o void:** libera una autorización que todavía no se capturó.
- **Reembolso:** devuelve total o parcialmente un importe ya capturado. No es lo mismo que cancelar una autorización.

El ciclo básico es:

```text
CREATED -> AUTHORIZED -> CAPTURED -> PARTIALLY_REFUNDED -> REFUNDED
                 |             |
                 |             +-> (reembolsos hasta cubrir el total)
                 +-> VOIDED

CREATED -> DECLINED
CREATED -> FAILED
```

`DECLINED`, `FAILED`, `VOIDED` y `REFUNDED` son terminales en V5. `CREATED` es transitorio del flujo síncrono.

## Reglas de transición

Antes de ejecutar una acción, valida el estado actual y el importe:

- capturar requiere estado `AUTHORIZED` y captura el total autorizado;
- anular requiere `AUTHORIZED`;
- reembolsar requiere `CAPTURED` o `PARTIALLY_REFUNDED`;
- el total reembolsado acumulado no supera el total capturado;
- un comando repetido con la misma clave de solicitud de Playment devuelve su resultado previo; la referencia externa del proveedor es un identificador distinto y permanece estable durante sus reintentos técnicos.

Una transición no permitida no debe cambiar el pago ni el historial.

## Distinguir resultados

- **Rechazo de negocio:** el proveedor decide no autorizar; el pago queda `DECLINED`.
- **Falla técnica antes del procesamiento:** el simulador garantiza que no ejecutó la acción. En autorización queda `FAILED`; en captura, anulación o reembolso se conserva el estado anterior.
- **Resultado desconocido:** no se sabe si el proveedor procesó la operación. V5 no lo simula; V7 estudiará consistencia, conciliación y recuperación.

No conviertas una falla técnica en un rechazo de negocio: tienen consecuencias distintas para el ciclo de vida.

## Captura no es liquidación

Capturar confirma el pago con el proveedor. No implica que el dinero ya haya sido transferido a una cuenta bancaria del comercio. La liquidación y conciliación con el proveedor están fuera de V5 y se incorporarán en V7.

## Pagos y billeteras

El pago externo simulado es independiente de las transferencias de billetera. En V5 crear, capturar o reembolsar un pago no cambia el saldo interno del cliente. El objetivo es estudiar el ciclo y el contrato con el proveedor antes de modelar liquidaciones.
