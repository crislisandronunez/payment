# Guía V2.1 — Modelo relacional y esquema

## Objetivo

Traducir el dominio de V1 a tablas relacionadas sin perder sus reglas financieras ni duplicar innecesariamente la fuente de verdad.

## De conceptos a relaciones

V2 usa PostgreSQL. El siguiente contrato relacional es la base obligatoria del esquema; la implementación puede añadir columnas técnicas no autoritativas, pero no cambiar estas relaciones ni guardar un saldo duplicado.

| Tabla | Columnas de dominio requeridas |
|---|---|
| `customers` | `id UUID` (PK), `created_at TIMESTAMPTZ` (no nulo). |
| `accounts` | `id UUID` (PK), `customer_id UUID` (FK nullable), `account_type` (`CUSTOMER` o `SYSTEM`), `currency CHAR(3)`, `created_at TIMESTAMPTZ` (no nulo). |
| `transfers` | `id UUID` (PK), `source_account_id UUID` y `destination_account_id UUID` (FK a `accounts`), `amount NUMERIC`, `currency CHAR(3)`, `created_at TIMESTAMPTZ` (no nulo). Solo contiene transferencias completadas. |
| `ledger_entries` | `id UUID` (PK), `transfer_id UUID` (FK a `transfers`), `account_id UUID` (FK a `accounts`), `direction` (`DEBIT` o `CREDIT`), `amount NUMERIC`, `created_at TIMESTAMPTZ` (no nulo). |

Cada cliente tiene como máximo una cuenta `CUSTOMER`. Esa cuenta requiere `customer_id`; una cuenta `SYSTEM` no tiene cliente. Todas las cuentas usan la moneda única configurada en V1. La aplicación genera UUID para las entidades.

Los importes persistidos usan `NUMERIC`, que conserva decimales exactamente. La aplicación valida que cada valor tenga escala 2 antes de escribirlo y rechaza valores que requieran redondeo. La suma del ledger se calcula con aritmética decimal exacta y cada saldo resultante debe permanecer entre cero y expresarse con escala 2. La precisión máxima admitida por el motor de base de datos debe respetarse y cualquier exceso se rechaza, nunca se redondea silenciosamente. La API transmite importes y saldos como cadenas decimales con dos posiciones, según las guías V1.

Las relaciones se expresan mediante claves primarias y foráneas. Cada transferencia referencia sus cuentas de origen y destino; cada movimiento referencia una transferencia y una cuenta. La fuente de fondos simulada se representa como una cuenta `SYSTEM`.

## Claves y restricciones

- Cada fila tiene una clave primaria estable.
- Las claves foráneas impiden referencias a clientes, cuentas o transferencias inexistentes.
- Los campos obligatorios se definen como no nulos.
- Los importes de transferencia y movimiento se almacenan como `NUMERIC`, deben ser positivos y tener como máximo dos posiciones decimales. La aplicación valida la escala antes de persistir para evitar redondeos implícitos.
- El origen y el destino deben ser distintos.
- Un movimiento indica si es débito o crédito; una transferencia no puede tener más de un movimiento de cada tipo.
- Se aplica `UNIQUE (customer_id)` a las cuentas de cliente y `UNIQUE (transfer_id, direction)` a los movimientos.
- La coherencia entre tipo de cuenta y titular se protege con una restricción: `CUSTOMER` requiere titular y `SYSTEM` requiere titular nulo.

Las restricciones `CHECK`, `NOT NULL`, `UNIQUE` y las claves foráneas son herramientas diferentes: cada una protege una clase distinta de regla.

## Normalización y fuente de verdad

El saldo de V2 se calcula a partir de los movimientos. No se guarda además como un valor independiente, porque mantener dos representaciones autoritativas puede permitir que diverjan. La consulta puede sumar débitos y créditos con su signo correspondiente.

La transferencia y los movimientos representan datos relacionados pero distintos: la transferencia identifica la operación; el ledger registra su efecto en cada cuenta. No se debe crear una tabla que pierda la trazabilidad entre ambos.

## Límites de las restricciones

Una restricción de fila puede exigir que un importe sea positivo o que origen y destino sean distintos. Una clave foránea puede asegurar que una cuenta exista. En cambio, que cada transferencia confirmada tenga exactamente dos movimientos equilibrados involucra varias filas.

En V2, la aplicación inserta la transferencia, el débito y el crédito dentro de una misma transacción y solo confirma cuando las tres escrituras tuvieron éxito. No asumir que una restricción `CHECK` simple puede validar por sí sola una relación entre varias filas. La base admite como máximo un débito y un crédito por transferencia; la transacción de aplicación garantiza que ambas filas existan y tengan el mismo importe.

## Consultas e índices iniciales

Las consultas habituales son: buscar cuentas de un cliente, obtener movimientos de una cuenta en orden temporal y calcular su saldo. Se pueden agregar índices para las columnas de relación y para el patrón de consulta de movimientos, por ejemplo cuenta y fecha.

Un índice acelera algunas lecturas a cambio de espacio y costo en escrituras. V2 agrega índices justificados por consultas conocidas; el análisis profundo de rendimiento y cuellos de botella corresponde a V8.
