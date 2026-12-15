# Modelo de negocio — V2: Persistencia confiable

**Versión:** 2.0  
**Base:** Modelo de negocio V1 — Transferencias internas

## 1. Propósito

Ampliar Playment para que las cuentas, transferencias y movimientos contables se conserven en una base de datos relacional. V2 mantiene el mismo negocio de V1 y define qué significa que una operación financiera quede persistida de forma confiable.

Esta versión agrega durabilidad e integridad persistente; no agrega depósitos, pagos externos ni nuevas operaciones para el cliente.

## 2. Alcance

V2 conserva todas las capacidades y reglas de V1 y añade:

- Persistencia durable de clientes, cuentas, transferencias y movimientos contables en un almacén relacional.
- Recuperación del mismo estado financiero después de detener y reiniciar el servicio.
- Uso del registro de movimientos persistido como fuente de verdad para calcular los saldos.
- Registro atómico de una transferencia y sus dos movimientos contables.
- Integridad persistente de las relaciones y valores requeridos por el dominio.

## 3. Reglas y requisitos de persistencia

1. Los datos confirmados sobreviven al reinicio del servicio.
2. El almacén relacional es la fuente persistente de verdad para las entidades financieras de V2.
3. Una transferencia aceptada y sus movimientos contables se confirman juntos en una transacción de base de datos.
4. Si el registro falla antes de confirmar la transacción, no queda persistida ninguna parte de esa transferencia.
5. El servicio comunica que una transferencia se completó solo después de que la base de datos confirme la operación.
6. Una solicitud rechazada no agrega una transferencia completada ni movimientos contables.
7. El saldo se obtiene de los movimientos persistidos; no existe un saldo almacenado independiente que pueda contradecir el registro.
8. Las transferencias y los movimientos contables no se eliminan en cascada ni se modifican después de confirmarse.
9. Los valores confirmados respetan las reglas de integridad del dominio: importes positivos y referencias válidas.
10. En V2, las operaciones monetarias se procesan de forma estrictamente secuencial. El mecanismo que hace cumplir esta garantía se define en la guía V2.2; el procesamiento concurrente se incorpora en V4.

Las reglas financieras de V1 siguen vigentes: cuentas no negativas, movimientos equilibrados, conservación de fondos y ausencia de efectos ante un rechazo.

## 4. Entidades persistidas

- **Cliente:** identidad de negocio usada para relacionar una billetera con su propietario.
- **Cuenta:** cuenta de cliente o fuente de fondos simulada; conserva moneda y titularidad según su tipo.
- **Transferencia:** registro de una operación completada, sus cuentas de origen y destino, importe y fecha.
- **Movimiento contable:** débito o crédito vinculado a una transferencia y a una cuenta.

Una transferencia completada debe tener exactamente un débito y un crédito por el mismo importe. La aplicación los registra en una única transacción; las restricciones relacionales protegen las relaciones y valores que la base de datos puede comprobar directamente.

## 5. Integridad y ciclo de vida de los datos

- No se puede persistir una cuenta con un cliente inexistente cuando esa cuenta requiere titular.
- No se puede persistir una transferencia que refiera cuentas inexistentes.
- Los importes de transferencias y movimientos deben ser positivos y estar expresados en la moneda única de V1.
- No se puede borrar una cuenta que tenga historial contable.
- Una transferencia confirmada no se borra ni se edita; el historial financiero permanece como evidencia.
- Una instalación nueva se construye aplicando las migraciones V2 en orden; las migraciones futuras avanzan desde el último esquema aplicado.

## 6. Límites de V2

V2 no incluye:

- Idempotencia para solicitudes repetidas.
- Garantías de concurrencia para transferencias simultáneas.
- Replicación, múltiples bases de datos o consistencia distribuida.
- Caché, colas, procesamiento asíncrono o proveedores externos.
- Reembolsos, pagos a comercios o monedas múltiples.
- Copias de seguridad y recuperación ante desastres como capacidad operativa; se documentarán en V9.

## 7. Criterios de aceptación de V2

V2 cumple su modelo cuando:

- Una cuenta, una transferencia y su historial siguen disponibles después de reiniciar el servicio.
- Una transferencia confirmada tiene persistidos el registro de operación, el débito y el crédito.
- Una falla entre escrituras provoca la reversión de toda la transacción.
- Una transferencia rechazada no produce cambios persistentes.
- Los saldos calculados desde los movimientos coinciden con los resultados de V1.
- Las referencias, importes e historial persistidos respetan las reglas de integridad del dominio.
- El esquema puede reconstruirse y evolucionar de forma reproducible según el procedimiento técnico de V2.

## 8. Evolución prevista

V3 incorpora seguridad; V4 añade idempotencia y concurrencia segura. La existencia de una transacción de base de datos en V2 garantiza atomicidad de una operación, pero por sí sola no vuelve seguro el procesamiento de solicitudes simultáneas.
