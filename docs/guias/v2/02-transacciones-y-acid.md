# Guía V2.2 — Transacciones y ACID

## Objetivo

Entender cómo una transacción de base de datos mantiene un cambio financiero completo o lo revierte por completo.

## ACID

- **Atomicidad:** todos los cambios de una transferencia se confirman o ninguno.
- **Consistencia:** una transacción válida lleva la base de datos de un estado que respeta las reglas a otro estado que también las respeta.
- **Aislamiento:** las operaciones concurrentes no deben observar estados intermedios de otras transacciones; el grado de aislamiento depende del nivel configurado.
- **Durabilidad:** una vez confirmado el `COMMIT`, los datos deben sobrevivir al reinicio normal del servicio y de la base de datos según sus garantías de persistencia.

ACID describe propiedades de transacciones; no reemplaza el diseño de las reglas ni resuelve por sí solo todos los problemas de concurrencia.

## Transacción de una transferencia

En V2, el flujo conceptual es:

1. Validar formato e invariantes de negocio.
2. Iniciar una transacción.
3. Registrar la transferencia.
4. Registrar el débito en el origen.
5. Registrar el crédito en el destino.
6. Confirmar la transacción.
7. Responder que la operación quedó completada.

Si cualquier escritura falla antes de confirmar, se ejecuta `ROLLBACK`. No se responde éxito antes del `COMMIT`.

La carga de fondos de prueba sigue el mismo principio: su transferencia desde la fuente simulada y los dos movimientos se confirman juntos.

## Consistencia: aplicación y base de datos

La aplicación aplica reglas que requieren contexto, como verificar que el saldo permita la operación. La base de datos protege invariantes locales, como importe positivo, claves válidas y campos requeridos.

Ambas capas se complementan. Una validación previa en la aplicación no sustituye a una restricción de base de datos, y una restricción local no sustituye a la lógica necesaria para crear el par contable.

## Aislamiento y alcance de V2

Una transacción atómica no garantiza que dos solicitudes simultáneas no lean el mismo saldo y ambas lo gasten. El aislamiento y el control de concurrencia requieren decisiones y pruebas específicas.

V2 garantiza secuencialidad de forma explícita: se ejecuta una sola instancia de la aplicación y todas las operaciones que pueden cambiar saldos pasan por un único ejecutor serializado. Las solicitudes simultáneas esperan en esa cola; no se permite una segunda instancia ni un proceso alternativo que escriba transferencias o movimientos. La garantía depende de ese límite operativo y no de `READ COMMITTED` ni de la transacción por sí sola.

Las pruebas envían operaciones concurrentes que compiten por el mismo saldo y verifican que se ejecutan en un orden y que ninguna usa un saldo ya consumido. V4 reemplaza este límite global por coordinación en la base de datos, lo que permite paralelismo entre cuentas no relacionadas. No presentar una transacción como solución automática a la concurrencia.

## Fallos y recuperación

Prueba los fallos en distintos puntos: al insertar la transferencia, al insertar el débito y al insertar el crédito. En cada caso anterior al `COMMIT`, verifica que no persista ninguna parte. Después del `COMMIT`, verifica que el resultado completo permanezca.

No se deben capturar fallos de persistencia y devolver una respuesta de éxito. Un fallo de base de datos debe propagarse como operación no completada según el contrato de la API.
