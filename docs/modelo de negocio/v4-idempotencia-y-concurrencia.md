# Modelo de negocio — V4: Idempotencia y concurrencia

**Versión:** 4.0  
**Base:** Modelo de negocio V3 — Seguridad y control de acceso

## 1. Propósito

Permitir reintentos seguros de transferencias y aceptar operaciones simultáneas sin duplicar movimientos ni gastar fondos más de una vez. V4 reemplaza el uso secuencial de V2 por un contrato concurrente coordinado por la capa persistente.

V4 conserva las reglas financieras de V1, la persistencia de V2 y la identidad y autorización de V3.

## 2. Alcance

V4 añade:

- Una clave de idempotencia obligatoria para cada solicitud de transferencia.
- Reproducción del resultado original cuando se repite la misma solicitud.
- Rechazo de una misma clave usada con un contenido distinto.
- Procesamiento concurrente de transferencias, incluso cuando varias intentan usar el mismo saldo.
- Protección de las cuentas afectadas durante la validación del saldo y la escritura del ledger.
- Pruebas que demuestran el comportamiento con solicitudes duplicadas y simultáneas.

## 3. Reglas de idempotencia

1. Toda solicitud autenticada de transferencia incluye una clave de idempotencia única, generada por el cliente (UUID v4 recomendado). La clave no es una credencial de autenticación.
2. El ámbito de unicidad de la clave es el cliente autenticado y el tipo de operación `TRANSFER`.
3. La solicitud se identifica por una huella calculada con sus datos de negocio normalizados: cuenta de origen, cuenta de destino, importe y moneda.
4. Si se repite la misma clave con la misma huella, Playment devuelve el resultado original y no vuelve a crear transferencia ni movimientos.
5. Si se repite la misma clave con una huella distinta, la solicitud se rechaza con conflicto y no cambia el estado financiero.
6. La respuesta original de un resultado definitivo —aceptado o rechazado por una regla de negocio— se conserva y se reproduce para esa clave.
7. Un cliente que desea realizar una nueva instrucción, incluso después de un rechazo por saldo insuficiente, debe usar una clave nueva.
8. Una clave y su resultado se conservan junto con el historial financiero; no se expiran automáticamente en V4.
9. Los errores de autenticación o de formato que ocurren antes de aceptar la solicitud como una instrucción válida no reservan la clave.

## 4. Reglas de concurrencia

1. Se pueden procesar solicitudes de transferencia simultáneamente.
2. Toda transferencia aceptada conserva las invariantes financieras de V1, aunque coincida con otras solicitudes.
3. Si varias operaciones afectan una misma cuenta, sus validaciones y cambios se coordinan para que ninguna use un saldo ya consumido por otra.
4. Las operaciones que afectan cuentas comunes se coordinan sin ciclos de espera; la estrategia concreta se fija en la guía técnica V4.3.
5. El saldo se vuelve a calcular desde el ledger durante la sección coordinada antes de aceptar la transferencia.
6. Transferencia, débito, crédito y resultado de idempotencia se confirman juntos en una única transacción persistente.
7. Una falla antes del commit no deja movimientos, transferencia ni resultado parcial de idempotencia.
8. Las transferencias que afectan cuentas distintas pueden avanzar en paralelo.

## 5. Comportamiento ante solicitudes simultáneas

- **Misma clave, mismo contenido:** una solicitud crea el resultado; las demás reciben el mismo resultado final, sin repetir efectos.
- **Misma clave, distinto contenido:** una solicitud puede establecer el resultado; la otra recibe conflicto si su contenido no coincide con la huella registrada.
- **Claves distintas, misma cuenta de origen:** cada solicitud valida el saldo actualizado bajo protección; las que ya no tienen fondos se rechazan.
- **Transferencias en sentidos opuestos:** la coordinación de cuentas evita interbloqueos y no deja saldos parciales.
- **Respuesta perdida después del commit:** el cliente repite con la misma clave y recibe el resultado ya persistido.

## 6. Fuera de alcance

V4 no incluye:

- Idempotencia de operaciones de proveedores externos; se definirá en V5.
- Reintentos automáticos de llamadas externas, mensajería o circuit breakers.
- Ejecución asíncrona de transferencias.
- Despliegues con almacenamiento financiero distribuido entre varias bases de datos.
- Optimización de alto volumen, caché de saldos o escalado horizontal.

## 7. Criterios de aceptación de V4

V4 cumple su modelo cuando:

- Repetir una solicitud aceptada con la misma clave y contenido no cambia saldos ni crea movimientos adicionales.
- La misma clave con contenido diferente se rechaza sin efectos.
- Repetir una respuesta de rechazo reproduce el resultado original; una nueva instrucción requiere una clave nueva.
- Dos solicitudes simultáneas que intentan gastar más fondos de los disponibles no producen saldo negativo.
- Transferencias simultáneas en direcciones opuestas conservan los fondos y el par contable.
- Una falla antes del commit no deja datos parciales y el reintento con la misma clave puede completar la operación.
- Las transferencias sobre cuentas no relacionadas pueden ejecutarse concurrentemente.
- Todas las reglas de acceso de V3 continúan aplicándose a cada solicitud.
