# Guía V4.2 — Concurrencia y paralelismo

## Objetivo

Entender cómo se comportan las transferencias cuando varias solicitudes están activas al mismo tiempo y cómo preservar los invariantes financieros.

## Conceptos

- **Concurrencia:** varias operaciones progresan durante periodos que se superponen; pueden alternarse aunque haya un solo núcleo.
- **Paralelismo:** varias operaciones se ejecutan literalmente al mismo tiempo en distintos hilos o núcleos.
- **Condición de carrera:** el resultado depende del orden de intercalado de operaciones que acceden a estado compartido.

Una API web puede recibir solicitudes concurrentes aunque cada petición se atienda en un hilo distinto. La base de datos también ejecuta transacciones concurrentes.

## Carrera de saldo

Supón que una cuenta tiene 1 000 unidades y llegan dos transferencias distintas de 700:

1. Ambas leen saldo 1 000.
2. Ambas concluyen que hay fondos.
3. Ambas registran un débito de 700.

Sin coordinación podrían completarse las dos y violar la invariante de saldo no negativo. Validar el saldo en código no basta si la lectura y la escritura pueden intercalarse.

## Estrategia V4

V4 usa PostgreSQL y bloquea las filas de las cuentas afectadas dentro de la transacción. Después de adquirir los locks, vuelve a calcular el saldo del ledger y valida la operación.

Las transferencias que comparten cuentas se serializan sobre esas filas. Operaciones que afectan conjuntos de cuentas diferentes pueden avanzar a la vez. Este enfoque preserva paralelismo sin permitir que dos instrucciones gasten simultáneamente el mismo saldo.

## Orden de locks

Una transferencia A→B y otra B→A podrían bloquear primero A y B en órdenes opuestos, generando un interbloqueo. Todas las operaciones deben adquirir los locks en el mismo orden determinista, por ejemplo, ordenando los identificadores de cuenta.

El orden debe aplicarse a transferencias de clientes y a movimientos de la fuente simulada. No mantengas locks durante trabajo externo o espera innecesaria.

## Alcance

La idempotencia resuelve solicitudes repetidas de una misma intención. Los locks resuelven interferencia entre intenciones distintas que comparten cuentas. Ninguno reemplaza al otro.

V4 documenta una sola base PostgreSQL. Coordinación entre múltiples bases o regiones y control distribuido de concurrencia quedan para una evolución posterior.
