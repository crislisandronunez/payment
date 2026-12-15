# Ejercicios V7 — Sistemas distribuidos, resiliencia y conciliación

Estos ejercicios usan los flujos de V5 y V6 con un Payment Simulator y Settlement Simulator capaces de inyectar fallos deterministas.

## Documentos relacionados

- [Modelo de negocio V7 — Sistemas distribuidos, resiliencia y conciliación](../../modelo%20de%20negocio/v7-distribucion-resiliencia-y-conciliacion.md)
- [V7.1 — Consistencia y límites distribuidos](../../guias/v7/01-consistencia-y-limites-distribuidos.md)
- [V7.2 — Sagas y compensaciones](../../guias/v7/02-sagas-y-compensaciones.md)
- [V7.3 — Resiliencia y fallos del proveedor](../../guias/v7/03-resiliencia-y-fallos.md)
- [V7.4 — Conciliación y liquidación simulada](../../guias/v7/04-conciliacion-y-liquidacion.md)

## A. Consistencia distribuida

### Ejercicio 1 — Mapa de fuentes de verdad

Dibuja Playment/PostgreSQL, Kafka, Payment Simulator y Settlement Simulator. Para cada dato, indica cuál componente es su fuente de verdad.

**Criterios de validación:** se separan el estado local confirmado, el estado del proveedor y los eventos/notificaciones; no se supone una transacción global.

### Ejercicio 2 — Timeout ambiguo

El simulador procesa una captura pero Playment pierde la respuesta. Describe el estado local antes y después de consultar al proveedor.

**Criterios de validación:** el pago no se marca como rechazado ni capturado hasta confirmar; la operación queda desconocida y bloquea transiciones incompatibles.

### Ejercicio 3 — Reintento seguro

Reintenta una operación que falló antes de ser enviada y compara con el caso en que el proveedor la procesó pero se perdió la respuesta.

**Criterios de validación:** el primer caso puede reintentarse con la misma identidad; el segundo se consulta/conciliar antes de repetir el efecto.

## B. Sagas y compensaciones

### Ejercicio 4 — Workflow de checkout

Modela los pasos authorize → capture y los estados persistidos de cada paso.

**Criterios de validación:** ningún paso mantiene una transacción SQL abierta durante una llamada externa; el workflow puede reanudarse tras reiniciar.

### Ejercicio 5 — Captura definitivamente fallida

Haz que la autorización se confirme y que el simulador confirme que la captura no se procesó.

**Criterios de validación:** el workflow intenta void como compensación; solo se considera compensado tras confirmación del proveedor.

### Ejercicio 6 — Captura de resultado desconocido

Haz que la captura se procese externamente pero la respuesta se pierda.

**Criterios de validación:** no se envía void ni reembolso a ciegas; el workflow espera consulta o conciliación.

### Ejercicio 7 — Compensación fallida

Después de una captura definitivamente fallida, haz que el void también falle o quede desconocido.

**Criterios de validación:** el workflow conserva el historial, no informa compensación completa y queda disponible para recuperación.

## C. Resiliencia

### Ejercicio 8 — Timeouts y fallas

Configura al simulador para responder antes del timeout, después del timeout y con una falla antes de procesar.

**Criterios de validación:** cada resultado se clasifica correctamente; un timeout posterior al envío no se convierte en un rechazo de negocio.

### Ejercicio 9 — Política de reintentos

Configura fallas temporales confirmadas sin efecto y un rechazo de negocio.

**Criterios de validación:** los reintentos son acotados, conservan la misma referencia idempotente externa y usan espera creciente con jitter; el rechazo no se reintenta automáticamente.

### Ejercicio 10 — Circuit breaker

Provoca fallas repetidas del proveedor hasta abrir el breaker y luego restablece el simulador.

**Criterios de validación:** con breaker abierto no se envían llamadas; no se fabrican éxitos; una prueba semia abierta permite verificar recuperación.

### Ejercicio 11 — Bulkhead

Simula llamadas al proveedor lentas y satura el límite de concurrencia.

**Criterios de validación:** el límite contiene el consumo de recursos; las solicitudes excedentes no producen efectos en el proveedor ni estados de éxito.

## D. Conciliación y liquidación

### Ejercicio 12 — Informe coincidente

Importa un informe completo con capturas y reembolsos que coinciden exactamente con las operaciones de Playment.

**Criterios de validación:** las líneas se emparejan por referencia, tipo, importe y moneda; el neto se calcula como capturas menos reembolsos.

### Ejercicio 13 — Informe duplicado

Importa dos veces el mismo `reportId` con sus `reportLineId` y luego reenvía una línea con el mismo ID y contenido distinto.

**Criterios de validación:** reimportar la misma línea y contenido es inocuo; reutilizar el `reportLineId` con contenido distinto rechaza atómicamente el informe con `409 REPORT_LINE_CONFLICT` sin sobrescribir; no se duplican operaciones, casos ni totales.

### Ejercicio 14 — Discrepancias

Prueba dos líneas con `reportLineId` distintos y la misma referencia externa, una operación desconocida localmente, una diferencia de importe y una operación local ausente de un informe.

**Criterios de validación:** dos líneas con IDs distintos y la misma referencia externa crean una diferencia duplicada; cada diferencia crea un caso trazable; la ausencia solo se declara si el informe está completo; no se edita el historial original.

### Ejercicio 15 — Resolver una operación desconocida

Concilia una captura desconocida mediante consulta al proveedor y luego mediante un informe completo.

**Criterios de validación:** el resultado se aplica una sola vez; una captura confirmada actualiza el estado y sus eventos; una operación confirmada sin efecto deja disponible un nuevo intento con nueva intención.

### Ejercicio 16 — Liquidación simulada

Intenta marcar como `SETTLED` un lote coincidente y otro con diferencias sin resolver. Repite la acción válida y prueba resolver un caso como cliente común y como operador de conciliación.

**Criterios de validación:** solo el principal interno del perfil `test` puede usar la ruta de resolución; el principal de cliente no puede hacerlo; queda auditoría con actor, motivo y evidencia; repetir la liquidación devuelve la misma referencia; `SETTLED` representa la liquidación ficticia del proveedor al comercio, no un movimiento de Playment ni dinero real.

## E. Prueba integradora

### Ejercicio 17 — Pago resiliente de extremo a extremo

Ejecuta un checkout con autorización aprobada, timeout después de procesar captura, recuperación mediante consulta y conciliación de settlement. Repite el informe y procesa los eventos de V6.

**Criterios de validación:** no hay doble captura, los estados terminan coherentes, el settlement se importa una vez, los eventos son idempotentes y el historial original permanece inmutable.

## Autoevaluación

Antes de avanzar a V8, deberías poder explicar:

- por qué no existe una transacción ACID única entre PostgreSQL y un proveedor;
- cómo distinguir rechazo, falla segura y resultado desconocido;
- cuándo compensar y por qué una compensación no es un rollback;
- por qué los reintentos necesitan idempotencia y límites;
- cómo un circuito abierto evita empeorar una dependencia caída;
- cómo se concilia un informe sin corregir silenciosamente el historial.
