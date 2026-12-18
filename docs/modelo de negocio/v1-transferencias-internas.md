# Modelo de negocio — V1: Transferencias internas

**Versión:** 1.0  
**Tipo de proyecto:** Simulación educativa; no procesa dinero real.

## 1. Propósito

Definir la primera versión de Playment: una billetera simulada en la que clientes pueden transferir fondos entre sus cuentas. Esta versión establece las reglas financieras básicas sobre las que se apoyarán las siguientes etapas de aprendizaje.

El documento describe el comportamiento del negocio, no una arquitectura ni una tecnología de implementación. Estas reglas constituyen la definición final de V1; cualquier evolución del alcance se documentará en una versión posterior, sin modificar esta.

## 2. Alcance

V1 permite:

- Crear clientes y una cuenta de billetera por cliente.
- Consultar el saldo y los movimientos de una cuenta propia.
- Transferir fondos entre dos cuentas de clientes dentro de Playment.
- Registrar cada transferencia aceptada como un débito y un crédito vinculados.
- Preparar escenarios de prueba con fondos simulados.

En V1 todas las cuentas usan una única moneda configurada para el sistema. No se convierte entre monedas ni se calculan comisiones.

## 3. Fuera de alcance

V1 no incluye:

- Dinero, bancos, tarjetas o proveedores de pago reales.
- Depósitos o retiros iniciados por clientes.
- Pagos a comercios, autorización o captura de pagos externos.
- Conversión de moneda, crédito, intereses o comisiones.
- Reembolsos, cancelaciones posteriores o contracargos.
- Operaciones pendientes o procesamiento asíncrono.
- Una garantía de idempotencia para solicitudes repetidas; se incorporará en una versión posterior.

## 4. Actores

- **Cliente:** posee una billetera y puede consultar sus datos o solicitar transferencias desde ella.
- **Sistema Playment:** valida las reglas, registra las operaciones y mantiene el historial financiero.
- **Fuente de fondos simulada:** cuenta de sistema con saldo de prueba configurado por el entorno educativo para preparar escenarios. No representa un banco ni un proveedor externo.

La regla de negocio exige que el cliente opere únicamente sobre su propia cuenta. El mecanismo técnico de autenticación y autorización se definirá en una versión posterior.

## 5. Conceptos del dominio

- **Cliente:** persona simulada identificada por el sistema.
- **Cuenta de billetera:** cuenta asociada a un cliente y denominada en la moneda única de V1.
- **Transferencia:** instrucción interna para mover un importe entre dos cuentas.
- **Movimiento contable:** débito o crédito inmutable asociado a una transferencia.
- **Saldo:** suma de los movimientos contabilizados de una cuenta.
- **Fuente de fondos simulada:** cuenta de sistema usada únicamente para cargar fondos de prueba antes de ejecutar escenarios.

Los fondos iniciales se preparan como transferencias desde la fuente de fondos simulada. Su saldo debe ser suficiente para la carga y no puede quedar negativo. V1 no ofrece una operación de recarga a clientes ni una forma de aumentar el saldo de esa fuente durante la operación normal.

## 6. Reglas de negocio

1. Cada cliente tiene como máximo una cuenta de billetera en V1.
2. Toda cuenta de cliente comienza sin saldo. Los fondos de prueba se cargan desde la fuente simulada mediante la preparación controlada del escenario.
3. La fuente de fondos simulada comienza con un saldo de prueba definido al preparar el escenario y no puede quedar negativa.
4. Una transferencia debe tener una cuenta de origen, una cuenta de destino y un importe positivo.
5. El origen y el destino deben ser cuentas distintas y estar registradas en Playment.
6. El cliente solicitante debe ser propietario de la cuenta de origen.
7. El origen debe tener saldo suficiente para cubrir el importe completo.
8. Los importes y saldos se representan exactamente con dos posiciones decimales en la moneda única configurada. No se admiten punto flotante binario, importes con más de dos posiciones decimales ni redondeo silencioso; las validaciones de precisión y escala se definen en la guía V1.2.
9. Una transferencia aceptada produce un débito en el origen y un crédito del mismo importe en el destino.
10. Ambos movimientos forman una sola operación de negocio: se registran juntos o no se registra ninguno.
11. Una transferencia válida queda completada inmediatamente. No existe estado pendiente en V1.
12. Una solicitud inválida o sin fondos suficientes se rechaza y no produce movimientos contables.
13. Los movimientos ya contabilizados no se editan ni eliminan.
14. Una transferencia repetida se considera una nueva solicitud en V1. El cliente no debe reintentar automáticamente una operación de resultado incierto; la protección idempotente se especificará en V4.

## 7. Invariantes financieras

- El saldo de una cuenta nunca puede ser negativo.
- Para cada transferencia completada, la suma del débito y el crédito asociados es cero.
- Una transferencia no crea ni destruye fondos: solo los mueve entre cuentas.
- La suma de los saldos de todas las cuentas de Playment se conserva durante las transferencias, incluida la fuente simulada.
- El saldo debe corresponder a la suma de los movimientos contabilizados de la cuenta.
- Una operación rechazada no cambia los saldos ni el historial contable.
- Una transferencia no puede quedar aplicada solo en el origen o solo en el destino.
- El historial contable es la evidencia de las operaciones aceptadas y no se modifica retroactivamente.

La fuente simulada representa el origen controlado de los fondos de prueba; no cambia las reglas de conservación de las transferencias entre clientes.

## 8. Flujo de una transferencia

1. El cliente solicita mover un importe desde su cuenta a otra cuenta de Playment.
2. El sistema valida que las cuentas existan, que sean distintas, que el solicitante sea propietario del origen, que el importe sea válido y que haya saldo suficiente.
3. Si alguna regla falla, la solicitud se rechaza sin movimientos contables.
4. Si todas las reglas se cumplen, se registra el débito y el crédito vinculados como una única transferencia completada.
5. Los saldos reflejan ambos movimientos y la transferencia aparece en el historial correspondiente.

## 9. Criterios de aceptación de V1

V1 cumple el modelo cuando:

- Una transferencia válida mueve exactamente el mismo importe entre las dos cuentas.
- Las transferencias por importe cero, negativo o superior al saldo disponible se rechazan.
- No se puede transferir a la misma cuenta ni desde una cuenta inexistente.
- Un cliente no puede ordenar una transferencia desde una cuenta ajena.
- Una transferencia rechazada no deja cambios parciales en saldos ni movimientos.
- El historial permite relacionar el débito y el crédito de cada transferencia completada.
- La preparación de fondos de prueba queda diferenciada de una recarga real, que está fuera del alcance.
- No se puede cargar una billetera por un importe superior al saldo disponible en la fuente simulada.

## 10. Evolución prevista

Las siguientes versiones podrán ampliar el dominio con persistencia, seguridad, idempotencia, pagos simulados, procesamiento asíncrono y operación distribuida. Esas capacidades no se presuponen en V1. Cualquier cambio en este alcance se documentará en una nueva versión, sin alterar una versión previamente acordada.
