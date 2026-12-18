# Guía V5.3 — Idempotencia y operaciones de pago

## Objetivo

Aplicar el contrato de idempotencia de V4 a las distintas acciones del ciclo de pago y evitar que una repetición duplique una autorización, captura o reembolso.

## Intenciones separadas

Cada acción es una intención de negocio distinta:

- crear/autorización de un pago;
- capturar el pago;
- anular la autorización;
- emitir un reembolso.

Cada comando enviado a Playment tiene su propia clave de solicitud, ámbito y huella. Su ámbito es el actor autenticado, el tipo de comando y la clave. Repetir la misma intención usa la misma clave; una nueva acción sobre el mismo pago usa una clave nueva.

Una captura no comparte la clave de creación. Un reembolso tampoco reutiliza la clave de captura. Así, la repetición de una operación devuelve su resultado original sin impedir una transición posterior válida.

## Dos límites de idempotencia

1. **Clave de solicitud de Playment:** la envía el actor que solicita el comando. Playment la usa para reproducir la respuesta de esa intención y no la reenvía al proveedor.
2. **Referencia idempotente externa:** la genera y persiste Playment para una operación concreta del Payment Simulator. Es diferente de la clave de solicitud, se mantiene estable para reintentos técnicos y consultas de estado, y permite al simulador deduplicar esa operación.

Una nueva intención del cliente crea una nueva referencia externa si llega a iniciar una nueva operación. Nunca se cambia la referencia de una operación cuyo resultado es desconocido.

## Contrato HTTP de comandos

Las rutas de V5 usan `/api/v1` y los errores mantienen el formato de V1.3.

- `POST /api/v1/payments`: cliente autenticado; requiere `Idempotency-Key` UUID v4 y cuerpo `{ "merchantId": "uuid", "amount": "12.50", "instrumentToken": "tok_test_example" }`. `customerId` se obtiene del principal, no del cuerpo. Responde `201 Created` con `paymentId`, `merchantId`, `amount` (cadena decimal con dos posiciones), `currency`, `status`, `createdAt`, `updatedAt` y `providerReference` (nula si aún no existe).
- `GET /api/v1/payments/{paymentId}`: devuelve el pago solo a su cliente propietario; si no existe o no pertenece al principal, responde `404 PAYMENT_NOT_AVAILABLE`.
- `POST /internal/test/v1/payments/{paymentId}/capture` y `/void`: requieren el encabezado `Idempotency-Key` y un principal `MERCHANT_SIMULATOR`. No aceptan cuerpo.
- `POST /internal/test/v1/payments/{paymentId}/refund`: requiere `Idempotency-Key`, el mismo principal y cuerpo `{ "amount": "12.50" }`.

Las tres rutas internas solo existen con el perfil `test`; no se registran en el perfil normal ni son accesibles con una sesión de cliente. Los comandos internos válidos responden `200 OK` con `paymentId`, `operationId`, `amount`, `currency`, `status` y `updatedAt`. Los importes son cadenas decimales canónicas con exactamente dos posiciones, conforme a V1.2. Una transición incompatible responde `409 INVALID_PAYMENT_STATE`; un reembolso superior al importe restante responde `409 REFUND_EXCEEDS_CAPTURED_AMOUNT`; un cuerpo o importe inválidos responden `400 INVALID_REQUEST`. Los errores de clave ausente o inválida usan `IDEMPOTENCY_KEY_REQUIRED` o `INVALID_IDEMPOTENCY_KEY` según V4.1; la misma clave con contenido diferente responde `409 IDEMPOTENCY_KEY_REUSED`. Si la misma clave y huella ya tienen un comando en curso, responde temporalmente `409 IDEMPOTENCY_REQUEST_IN_PROGRESS`; no es el resultado final ni se guarda como tal, por lo que el cliente reintenta con la misma clave. Si otro comando intenta cambiar ese pago mientras hay una operación externa en curso, responde `409 PAYMENT_OPERATION_IN_PROGRESS` sin reservar la nueva clave ni llamar al proveedor. Una falla técnica garantizada antes del procesamiento responde `503 SERVICE_UNAVAILABLE` y deja el estado previo sin cambios; esa respuesta definitiva se reproduce con la misma clave y un nuevo intento de negocio requiere otra. Repetir un comando final con la misma clave devuelve el mismo código y cuerpo.

## Estado y transacción local

V5 persiste las claves de comandos de pago en `payment_command_idempotency`, separada de `transfer_idempotency` de V4. Sus columnas obligatorias son `actor_type` (`CUSTOMER` o `MERCHANT_SIMULATOR`), `actor_id UUID`, `command_type` (`CREATE_PAYMENT`, `CAPTURE`, `VOID` o `REFUND`), `idempotency_key UUID`, `request_hash BYTEA` de 32 bytes, `command_state` (`IN_PROGRESS` o `FINAL`), `http_status SMALLINT` nullable mientras está en curso, `response_body JSONB` nullable mientras está en curso, `payment_id UUID` nullable, `operation_id UUID` nullable y `created_at TIMESTAMPTZ`. Una fila `IN_PROGRESS` no tiene aún código ni cuerpo de respuesta; una fila `FINAL` debe tener ambos. La clave primaria de idempotencia es `(actor_type, actor_id, command_type, idempotency_key)`. El principal autenticado determina tipo e ID del actor; nunca se toman del cuerpo. La huella incluye el `paymentId` de la ruta y todos los campos de negocio normalizados del comando; excluye cabeceras de transporte y datos de correlación.

Al aceptar el comando, una transacción corta bloquea la fila del pago (si ya existe), valida que no haya otra operación en curso, inserta la reserva idempotente y el registro de operación con su referencia externa estable; para `CREATE_PAYMENT`, también crea el pago. El registro de operación contiene `payment_id` y `operation_state` (`IN_PROGRESS` o `FINAL`); un índice único parcial sobre `payment_id` donde `operation_state = 'IN_PROGRESS'` garantiza como máximo una operación externa en curso por pago. Se confirma la transacción antes de llamar al simulador, sin mantener locks durante trabajo externo. Una respuesta final del simulador se registra en otra transacción que actualiza el pago y la operación, marca el comando `FINAL`, guarda código y cuerpo de respuesta y libera la operación en curso.

Una solicitud duplicada con la misma clave y huella no vuelve a llamar al proveedor: si la primera sigue en curso, responde temporalmente `IDEMPOTENCY_REQUEST_IN_PROGRESS`; una clave con otra huella responde conflicto. Los errores de formato, autenticación o rechazo antes de aceptar el comando no reservan la clave. Los rechazos definitivos de negocio de un comando aceptado y las respuestas definitivas del proveedor se guardan y reproducen. Los registros de idempotencia no expiran automáticamente y se conservan al menos durante el mismo ciclo de vida que el historial de pagos y operaciones. La referencia externa del Payment Simulator permanece en el registro de operación y no se usa como clave de solicitud de Playment.

La llamada al simulador y las transacciones locales no comparten una transacción ACID. Si el proceso cae con una operación aún `IN_PROGRESS`, no la reenvíes ni aceptes otra transición para ese pago; V5 no resuelve ese resultado incierto y V7 lo consulta o concilia usando la misma referencia externa. No afirmes que una transacción SQL local vuelve atómica la interacción entre dos sistemas.

## Reglas de reintento

- La repetición de un comando con la misma clave de solicitud y contenido devuelve su respuesta original.
- La misma clave de solicitud con contenido diferente se rechaza.
- Una falla técnica garantizada antes del procesamiento no avanzó el estado del proveedor. Para iniciar un nuevo intento de negocio se usa una nueva clave de solicitud y, si se crea una operación externa nueva, una referencia externa nueva.
- Los reintentos técnicos de una operación externa ya aceptada por Playment conservan su referencia externa aunque la solicitud original del cliente no se repita.
- Un resultado desconocido no debe tratarse como falla segura; su recuperación se documenta en V7.

## Ejemplos

- Si una captura se completó pero el cliente perdió la respuesta, repetir la misma clave de solicitud reproduce el resultado; Playment no crea una nueva referencia ni vuelve a capturar.
- Si un reembolso se completó, la misma clave devuelve el mismo reembolso; una segunda devolución intencional requiere otra clave y vuelve a comprobar el saldo reembolsable.
- Si una autorización fue rechazada, la misma clave de solicitud reproduce el rechazo; un intento nuevo de pago requiere una nueva clave de creación.
