# Ejercicios V2 — Persistencia confiable

Estos ejercicios aplican el modelo de negocio V2 y las guías relacionadas. Se resuelven durante la implementación posterior a la documentación. La base de datos elegida para esta versión es PostgreSQL.

## Documentos relacionados

- [Modelo de negocio V2 — Persistencia confiable](../../modelo%20de%20negocio/v2-persistencia-confiable.md)
- [V2.1 — Modelo relacional y esquema](../../guias/v2/01-modelo-relacional-y-esquema.md)
- [V2.2 — Transacciones y ACID](../../guias/v2/02-transacciones-y-acid.md)
- [V2.3 — Integridad, migraciones e índices](../../guias/v2/03-integridad-migraciones-e-indices.md)
- [V2.4 — Conexiones y pruebas de integración](../../guias/v2/04-conexiones-y-pruebas-de-integracion.md)

## A. Modelo relacional

### Ejercicio 1 — Implementar el esquema lógico

Implementa en PostgreSQL las cuatro tablas y relaciones requeridas por la guía V2.1. Dibuja el modelo resultante y compara sus columnas con el contrato documental.

**Criterios de validación:** se respetan los nombres, tipos y relaciones requeridos; se puede rastrear una transferencia hasta sus dos cuentas y movimientos; la fuente simulada se distingue de una cuenta de cliente.

### Ejercicio 2 — Restricciones

Implementa las restricciones `NOT NULL`, `CHECK`, `UNIQUE` y claves foráneas fijadas en la guía V2.1. Prueba inserciones inválidas para comprobar cuál regla rechaza cada una.

**Criterios de validación:** las restricciones protegen las reglas identificadas en la guía; no se atribuye a un `CHECK` de fila la validación de un total entre varias filas.

### Ejercicio 3 — Saldo derivado

Escribe una consulta conceptual o SQL que calcule el saldo de una cuenta a partir de débitos y créditos. Incluye una cuenta sin movimientos.

**Criterios de validación:** las cuentas nuevas devuelven saldo cero; los débitos reducen y los créditos aumentan el saldo; el resultado coincide con el ledger.

### Ejercicio 4 — Trazabilidad

Dado un identificador de transferencia, diseña una consulta que permita recuperar su origen, destino, importe y los movimientos asociados.

**Criterios de validación:** se puede verificar que existe un débito y un crédito por el mismo importe y que pertenecen a las cuentas correctas.

## B. Transacciones

### Ejercicio 5 — Secuencia atómica y serializada

Implementa la secuencia de escrituras de una transferencia y el ejecutor serializado requerido por V2. Señala el límite de inicio, `COMMIT` y `ROLLBACK`.

**Criterios de validación:** transferencia, débito y crédito pertenecen a una única transacción; el éxito solo se comunica tras el `COMMIT`; dos comandos monetarios no se ejecutan a la vez en la instancia V2.

### Ejercicio 6 — Fallos intermedios

Simula un fallo después de insertar la transferencia y otro después de insertar el débito, antes de insertar el crédito.

**Criterios de validación:** ambos casos terminan sin cambios persistidos; no queda una transferencia parcial ni un movimiento sin pareja.

### Ejercicio 7 — Mapa ACID

Para cada propiedad ACID, describe qué significa en Playment V2 y qué prueba o mecanismo da evidencia de ella.

**Criterios de validación:** distingue atomicidad de aislamiento; no afirma que ACID por sí solo resuelva las carreras entre solicitudes.

## C. Integridad y evolución del esquema

### Ejercicio 8 — Restricciones y borrado

Intenta insertar una transferencia con una cuenta inexistente, un importe inválido y una cuenta con historial que se quiere borrar.

**Criterios de validación:** las referencias inválidas y valores prohibidos se rechazan; el borrado no elimina movimientos financieros.

### Ejercicio 9 — Migraciones

Implementa la migración inicial del esquema V2 y una migración posterior que agregue un campo no obligatorio a una entidad.

**Criterios de validación:** ambas pueden aplicarse en orden desde una base vacía; no requieren cambios manuales fuera de las migraciones; una migración ya aplicada no se edita retroactivamente.

### Ejercicio 10 — Índices justificados

Identifica los índices necesarios para buscar cuentas de un cliente y listar movimientos de una cuenta por fecha. Explica qué consulta apoya cada índice.

**Criterios de validación:** cada índice responde a un patrón concreto; se reconoce su costo en espacio y escrituras.

## D. Pruebas y conexiones

### Ejercicio 11 — Persistencia tras reinicio

Registra clientes, cuentas y una transferencia completada. Reinicia el servicio y consulta de nuevo las cuentas y sus historiales.

**Criterios de validación:** los datos confirmados persisten y los saldos recalculados coinciden con los movimientos.

### Ejercicio 12 — Prueba de integración contra PostgreSQL

Prepara una base PostgreSQL de pruebas, aplica migraciones y verifica una transferencia válida y otra rechazada.

**Criterios de validación:** se comprueban tanto las respuestas como el estado persistido; el rechazo no modifica datos.

### Ejercicio 13 — Fallo de pool

Configura un pool pequeño para pruebas y provoca que las conexiones disponibles se ocupen temporalmente.

**Criterios de validación:** se observa el límite del pool y una solicitud no obtiene un falso éxito; las conexiones se liberan después del uso.

### Ejercicio 14 — Integración V1 + V2

Ejecuta el escenario de la fuente simulada, dos billeteras y una transferencia interna de V1, ahora con datos persistidos.

**Criterios de validación:** se conservan todas las invariantes de V1; el ledger y los saldos sobreviven a un reinicio; una falla antes del commit no deja efectos.

## Autoevaluación

Antes de avanzar, deberías poder explicar:

- qué aporta una clave foránea frente a una validación de aplicación;
- por qué los tres registros de una transferencia deben confirmarse en una transacción;
- qué diferencia hay entre atomicidad y aislamiento;
- por qué el saldo se deriva del ledger en V2;
- qué limitaciones tiene una base de datos en memoria para probar PostgreSQL;
- por qué la transacción aún no garantiza seguridad ante solicitudes simultáneas.
