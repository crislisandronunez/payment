# Ejercicios V5 — Pagos y simulador de proveedor

Estos ejercicios usan V5 sobre la idempotencia de V4 y la autenticación y autorización de V3. Todos los comercios, pagos e instrumentos son ficticios.

## Documentos relacionados

- [Modelo de negocio V5 — Pagos y simulador de proveedor](../../modelo%20de%20negocio/v5-pagos-y-simulador-de-proveedor.md)
- [V5.1 — Ciclo de vida de un pago](../../guias/v5/01-ciclo-de-vida-de-pago.md)
- [V5.2 — Diseño del simulador de proveedor](../../guias/v5/02-simulador-de-proveedor.md)
- [V5.3 — Idempotencia y operaciones de pago](../../guias/v5/03-idempotencia-y-operaciones-de-pago.md)
- [V5.4 — Seguridad y datos de pago](../../guias/v5/04-seguridad-y-datos-de-pago.md)

## A. Ciclo de vida

### Ejercicio 1 — Diagrama de estados

Dibuja todos los estados de pago de V5 y las transiciones permitidas. Marca estados terminales.

**Criterios de validación:** se representan autorización, rechazo, falla previa al procesamiento, captura, void y reembolsos parciales/totales; no hay transición desde `VOIDED` a `CAPTURED`.

### Ejercicio 2 — Autorización no es captura

Procesa un pago con resultado `APPROVE` y explica qué se sabe al quedar `AUTHORIZED` y qué falta para quedar `CAPTURED`.

**Criterios de validación:** el pago autorizado no se considera capturado ni liquidado; solo el comando de captura produce ese estado.

### Ejercicio 3 — Cancelar o reembolsar

Compara el resultado de cancelar una autorización con reembolsar un pago capturado.

**Criterios de validación:** el void solo aplica antes de captura; el reembolso solo después de captura; ambos tienen registros e idempotencia propios.

### Ejercicio 4 — Reembolsos parciales

Para un pago capturado de 10 000 unidades menores, registra reembolsos de 2 500, 3 000 y 4 500. Intenta luego reembolsar una unidad adicional.

**Criterios de validación:** los tres primeros suman exactamente el importe capturado; el pago termina `REFUNDED`; el último intento se rechaza sin efecto.

### Ejercicio 5 — Transiciones inválidas

Intenta capturar un pago rechazado, hacer void a uno ya capturado y reembolsar uno no capturado.

**Criterios de validación:** cada comando se rechaza y el estado e historial del pago permanecen sin cambios.

## B. Simulador

### Ejercicio 6 — Escenarios deterministas

Configura tokens ficticios para `APPROVE`, `DECLINE` y `TECHNICAL_FAILURE_BEFORE_PROCESSING`.

**Criterios de validación:** los resultados son repetibles y cada uno produce el estado descrito en el modelo; ningún escenario contacta un proveedor real.

### Ejercicio 7 — Fallo técnico por etapa

Simula una falla técnica en autorización, captura y reembolso.

**Criterios de validación:** autorización deja el intento `FAILED`; captura o reembolso conservan el estado previo; el simulador garantiza que no procesó la operación fallida.

### Ejercicio 8 — Control del simulador

Intenta cambiar el resultado del proveedor desde la API pública de un cliente y luego desde el entorno de pruebas controlado.

**Criterios de validación:** el cliente no puede forzar aprobaciones ni invocar comandos internos; la configuración funciona solo en pruebas/desarrollo.

## C. Idempotencia y concurrencia

### Ejercicio 9 — Crear pago repetido

Usa `POST /api/v1/payments` con `Idempotency-Key`, repite la solicitud con la misma clave y contenido y luego repite la clave con otro importe.

**Criterios de validación:** la ruta, cabecera y cuerpo coinciden con V5.3; la repetición devuelve el mismo pago y respuesta; el cambio de contenido genera conflicto sin crear un segundo pago; la persistencia respeta el ámbito de actor, comando y clave sin colisionar con `transfer_idempotency`.

### Ejercicio 10 — Captura repetida

Envía dos veces la misma captura con la misma clave, incluso en paralelo.

**Criterios de validación:** solo existe una captura; las respuestas corresponden al resultado original.

### Ejercicio 11 — Captura y void simultáneos

Intenta capturar y anular al mismo tiempo una misma autorización. Mantén una llamada externa en curso mientras envías el otro comando y una repetición de la misma solicitud.

**Criterios de validación:** solo una transición puede ganar; el segundo comando no llega al proveedor y recibe `409 PAYMENT_OPERATION_IN_PROGRESS`; la misma clave de la operación en curso recibe `409 IDEMPOTENCY_REQUEST_IN_PROGRESS` y, al finalizar la primera llamada, reproduce el resultado final; no aparecen efectos de ambas operaciones.

### Ejercicio 12 — Reembolsos concurrentes

Desde un pago con importe capturado limitado, intenta dos reembolsos simultáneos cuya suma supera el importe restante.

**Criterios de validación:** las operaciones se coordinan; los reembolsos aprobados nunca exceden el total capturado.

## D. Seguridad y datos

### Ejercicio 13 — Inspección de datos

Revisa base de datos, logs y respuestas después de crear, capturar y reembolsar un pago.

**Criterios de validación:** no aparece PAN, CVV, token de sesión ni secreto; solo hay referencias ficticias y resultados necesarios.

### Ejercicio 14 — Acceso por titularidad

Un cliente intenta consultar el pago de otro cliente y usar su ID al solicitar void o refund.

**Criterios de validación:** el acceso se deniega sin revelar datos ni cambiar el pago; las rutas de control del simulador no son accesibles.

## E. Prueba integradora

### Ejercicio 15 — Flujo completo V5

Ejecuta un pago autorizado y capturado, otro rechazado, uno anulado y uno reembolsado parcialmente hasta completar el reembolso. Repite al menos una solicitud con la misma clave.

**Criterios de validación:** los estados y resultados son correctos; cada acción es idempotente; los rechazos no tienen efectos; ninguna billetera cambia su saldo; no se usan datos reales.

## Autoevaluación

Antes de avanzar a V6, deberías poder explicar:

- qué diferencia autorización, captura, void, reembolso y liquidación;
- por qué una autorización aprobada no equivale a dinero ya liquidado;
- cómo se usan claves idempotentes distintas para acciones diferentes;
- qué diferencia una denegación de negocio de una falla técnica previa al procesamiento;
- por qué una llamada a un proveedor y una transacción local no forman una sola transacción ACID;
- qué eventos asíncronos y webhooks quedan para las versiones siguientes.
