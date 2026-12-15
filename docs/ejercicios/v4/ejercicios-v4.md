# Ejercicios V4 — Idempotencia, concurrencia y paralelismo

Estos ejercicios aplican V4 sobre PostgreSQL y las reglas de acceso de V3. V5 depende del contrato de idempotencia definido aquí para procesar operaciones frente al proveedor simulado.

## Documentos relacionados

- [Modelo de negocio V4 — Idempotencia y concurrencia](../../modelo%20de%20negocio/v4-idempotencia-y-concurrencia.md)
- [V4.1 — Idempotencia y claves de solicitud](../../guias/v4/01-idempotencia-y-claves.md)
- [V4.2 — Concurrencia y paralelismo](../../guias/v4/02-concurrencia-y-paralelismo.md)
- [V4.3 — Bloqueos y aislamiento en PostgreSQL](../../guias/v4/03-bloqueos-y-aislamiento.md)
- [V4.4 — Pruebas de idempotencia y concurrencia](../../guias/v4/04-pruebas-de-concurrencia.md)

## A. Idempotencia

### Ejercicio 1 — Implementar el ámbito de la clave

Implementa el encabezado `Idempotency-Key` y el ámbito persistente definidos en la guía V4.1.

**Criterios de validación:** clientes distintos pueden usar el mismo UUID sin colisionar; la clave queda separada por tipo de operación; el cliente no define su identidad en el cuerpo.

### Ejercicio 2 — Misma clave, mismos datos

Envía dos veces la misma transferencia con el mismo encabezado `Idempotency-Key` y compara respuestas, saldos y ledger.

**Criterios de validación:** la segunda respuesta reproduce la primera y solo existe un débito y un crédito.

### Ejercicio 3 — Misma clave, datos diferentes

Repite el mismo `Idempotency-Key` cambiando el importe y luego la cuenta de destino.

**Criterios de validación:** cada variación se rechaza con conflicto y no crea movimientos ni altera el resultado original.

### Ejercicio 4 — Rechazo repetido

Intenta transferir más que el saldo disponible, repite la misma clave y después aumenta el saldo de prueba e intenta de nuevo con la clave original.

**Criterios de validación:** las dos solicitudes con la clave original reproducen el rechazo; una nueva clave representa la nueva intención y puede evaluarse con el saldo actualizado.

### Ejercicio 5 — Fallos alrededor del commit

Fuerza un fallo antes de confirmar la transacción y simula una respuesta perdida después del commit.

**Criterios de validación:** antes del commit no queda transferencia, ledger ni resultado idempotente; después del commit, repetir la clave devuelve el resultado persistido sin duplicar efectos.

## B. Concurrencia

### Ejercicio 6 — Gastar el mismo saldo

Una cuenta tiene 1 000 unidades. Lanza simultáneamente dos solicitudes con claves diferentes, cada una por 700 a cuentas distintas.

**Criterios de validación:** como máximo una transferencia se completa; el saldo de origen nunca es negativo; la otra solicitud recibe un rechazo de fondos.

### Ejercicio 7 — Duplicado simultáneo

Lanza varias solicitudes simultáneas con la misma clave y el mismo contenido.

**Criterios de validación:** todas observan el mismo resultado final y solo se registra una transferencia.

### Ejercicio 8 — Conflicto de contenido simultáneo

Lanza al mismo tiempo la misma clave con dos importes diferentes.

**Criterios de validación:** solo un contenido puede quedar asociado a la clave; el otro obtiene conflicto y no produce un segundo efecto.

### Ejercicio 9 — Direcciones opuestas

Con fondos suficientes en ambas cuentas, ejecuta al mismo tiempo una transferencia A→B y otra B→A.

**Criterios de validación:** ambas pueden completarse sin interbloqueo permanente; los movimientos están equilibrados y los fondos se conservan.

### Ejercicio 10 — Operaciones independientes

Ejecuta transferencias simultáneas entre pares de cuentas que no comparten origen ni destino.

**Criterios de validación:** ambas pueden progresar sin serialización innecesaria y mantienen las invariantes.

### Ejercicio 11 — Contención con la fuente simulada

Ejecuta cargas desde la fuente simulada hacia dos billeteras mientras una de ellas realiza una transferencia.

**Criterios de validación:** todas las rutas que modifican las cuentas respetan el mismo protocolo de locks; ni la fuente ni las billeteras quedan negativas.

## C. Esquema y bloqueos

### Ejercicio 12 — Registro de idempotencia

Implementa la tabla y restricción de unicidad documentadas en la guía V4.1. Verifica cómo se almacenan tanto un resultado aceptado como un rechazo definitivo.

**Criterios de validación:** la unicidad se impone en PostgreSQL; clave, respuesta y resultado financiero comparten la transacción correspondiente; el registro no expira automáticamente.

### Ejercicio 13 — Orden de locks

Implementa el orden de locks de la guía V4.2 para A→B y B→A y demuestra que ambos ordenan los UUID de cuenta de menor a mayor antes de adquirirlos.

**Criterios de validación:** las dos operaciones no intentan tomar primero cuentas distintas por razón de dirección; todos los caminos financieros siguen la misma regla.

## D. Prueba integradora

### Ejercicio 14 — Suite V4

Implementa una suite de pruebas automatizadas con duplicados secuenciales y concurrentes, contenido conflictivo, gasto concurrente, transferencias opuestas y operaciones independientes.

**Criterios de validación:** las pruebas usan PostgreSQL, coordinan el solapamiento sin depender de pausas fijas y verifican saldos, ledger, resultados idempotentes y ausencia de efectos parciales.

## Autoevaluación

Antes de avanzar a V5, deberías poder explicar:

- por qué una clave idempotente se conserva entre reintentos;
- qué sucede si se reutiliza con otro contenido;
- por qué idempotencia y bloqueo de filas resuelven problemas distintos;
- cómo dos solicitudes pueden aprobarse ambas si leen el mismo saldo sin coordinarse;
- por qué ordenar los locks evita interbloqueos entre transferencias opuestas;
- cómo demostrar con pruebas que no hubo doble gasto ni movimientos parciales.
