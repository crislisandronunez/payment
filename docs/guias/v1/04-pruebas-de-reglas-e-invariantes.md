# Guía V1.4 — Pruebas de reglas e invariantes

## Objetivo

Convertir las reglas de V1 en ejemplos verificables que detecten tanto resultados incorrectos como cambios parciales en el dinero.

## Capas de prueba

- **Pruebas de reglas de dominio:** comprueban importes, propiedad, saldo suficiente, origen/destino y resultados aceptados o rechazados sin depender de una base de datos. Pueden usar objetos temporales como datos de prueba; eso no constituye almacenamiento de la aplicación.
- **Pruebas de Application:** comprueban que los casos de uso coordinan las reglas y llaman a los puertos correspondientes mediante pruebas unitarias.
- **Pruebas de integración:** verifican persistencia, transacciones y restricciones reales. Se desarrollan con V2.
- **Pruebas de contrato:** comprueban que la API comunica el resultado documentado. El contrato se define en V1 y su verificación end-to-end se realiza cuando la API opera con persistencia en V2.

V1 implementa los casos de uso de Application, pero no implementa un repositorio en memoria para conservar datos entre llamadas. Los flujos que necesitan estado persistente se ejecutan como pruebas de integración al completar V2.

Las pruebas deben verificar el comportamiento observable del negocio, no detalles internos accidentales como nombres de métodos o estructura de paquetes.

## Probar casos y límites

Para cada regla, incluir al menos un caso permitido y uno rechazado. Comprobar límites como importe cero, el saldo exacto disponible y un importe apenas superior al saldo.

En una operación rechazada, comparar el estado antes y después: no basta con comprobar el mensaje de error; también hay que asegurar que saldos e historial no cambiaron.

## Probar invariantes

Después de cada transferencia aceptada, verificar que:

- el débito y el crédito tienen el mismo importe;
- la suma de ambos movimientos es cero;
- los saldos resultantes corresponden al historial;
- ningún saldo queda negativo;
- el total de fondos del sistema no cambia por una transferencia interna.

Para la fuente simulada, comprobar además que no se carguen fondos por encima de su saldo disponible.

## Casos negativos esenciales

- importe cero, negativo, fraccionario o fuera de rango;
- cuenta de origen o destino inexistente;
- origen igual al destino;
- cliente que no es propietario del origen;
- saldo insuficiente;
- carga inicial mayor que el saldo de la fuente simulada.

## Evitar pruebas débiles

Una prueba que solo verifica que una función se ejecutó no demuestra que el dinero se movió correctamente. Las aserciones deben comprobar importes, saldos, movimientos relacionados y ausencia de efectos ante un rechazo.
