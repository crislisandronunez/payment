# Guía V4.3 — Bloqueos y aislamiento en PostgreSQL

## Objetivo

Aplicar una estrategia concreta para serializar transferencias que compiten por las mismas cuentas sin bloquear operaciones no relacionadas.

## Bloqueo pesimista de cuentas

V4 utiliza bloqueo de filas de cuenta dentro de una transacción PostgreSQL:

1. Determinar las cuentas involucradas.
2. Ordenar sus identificadores de forma determinista.
3. Bloquear las filas en ese orden (`SELECT ... FOR UPDATE` o mecanismo equivalente).
4. Calcular el saldo de cada cuenta desde el ledger después de obtener los locks.
5. Validar fondos y registrar transferencia y movimientos.
6. Confirmar la transacción y liberar los locks.

Aunque el saldo se deriva del ledger, la fila de cuenta sirve como punto estable de coordinación. Todas las rutas que modifican una cuenta deben seguir el mismo protocolo.

## Límites de la transacción

La lectura del saldo, la validación bajo lock, la escritura del registro idempotente y la escritura de transferencia y ledger pertenecen a la operación transaccional. No hagas una comprobación de fondos fuera del lock y luego la trates como válida.

Usa transacciones cortas. No llames a servicios externos ni esperes interacción del usuario mientras mantienes locks. V5 introduce el simulador externo y tendrá que definir cuidadosamente cómo separar sus llamadas del ledger.

## Aislamiento

Los locks de fila y el nivel de aislamiento trabajan juntos. V4 documenta `READ COMMITTED` más locks explícitos en las filas de cuenta como estrategia de aprendizaje; no depende de que el nivel predeterminado detecte automáticamente la carrera.

Un lock correcto requiere que todas las escrituras financieras respeten el mismo protocolo. Una ruta alternativa que cambia saldo o ledger sin adquirir los locks puede invalidar la garantía.

## Interbloqueos y fallos

El orden determinista de locks reduce interbloqueos. Aun así, una base puede detectar un deadlock por otras interacciones; la transacción víctima se revierte y no debe dejar movimientos parciales.

En V4, un fallo transitorio de transacción no se convierte en éxito. El cliente puede repetir la misma intención con la misma clave de idempotencia. La política de reintentos automáticos del servicio se estudiará dentro de resiliencia en V7.

## No confundir

- Un lock evita que otra transacción protegida modifique la cuenta durante la sección crítica.
- Una clave idempotente reconoce una solicitud repetida.
- Una transacción ACID confirma o revierte un conjunto de escrituras.

Una implementación correcta necesita los tres comportamientos, pero cada uno protege una propiedad distinta.
