# Guía V4.1 — Idempotencia y claves de solicitud

## Objetivo

Hacer que un cliente pueda repetir una solicitud de transferencia sin crear efectos financieros duplicados.

## Por qué hacen falta reintentos seguros

Un cliente puede enviar una solicitud, perder la conexión antes de recibir respuesta y no saber si el servidor confirmó la operación. Si envía una nueva instrucción sin identificarla como repetición, puede mover el dinero dos veces.

La idempotencia permite asociar una intención y su resultado a una clave estable. Repetir esa intención devuelve el resultado anterior en lugar de volver a ejecutar sus efectos.

## Contrato de la clave

En V4, cada `POST /api/v1/transfers` incluye el encabezado obligatorio `Idempotency-Key` con un UUID v4 canónico. Si falta, responde `400 IDEMPOTENCY_KEY_REQUIRED`; si no es un UUID válido, responde `400 INVALID_IDEMPOTENCY_KEY`. La clave:

- se genera una vez por intención de negocio;
- tiene suficiente unicidad práctica, por ejemplo, un UUID v4;
- se reutiliza sin cambios en los reintentos de esa intención;
- no se reutiliza para una transferencia diferente;
- se asocia al cliente autenticado y al tipo de operación;
- no reemplaza autenticación ni autorización.

La clave no necesita ser secreta ni se debe usar como token de acceso. Su propósito es identificar una intención y evitar que colisiones mezclen operaciones distintas.

El servidor calcula una huella de los campos de negocio normalizados. La huella no debe depender del orden de propiedades JSON o de diferencias irrelevantes de formato.

## Resultados

| Clave | Huella | Resultado |
|---|---|---|
| Nueva | Cualquiera válida | Ejecuta y conserva el resultado. |
| Existente | Igual | Devuelve la respuesta original sin repetir efectos. |
| Existente | Distinta | Responde `409 IDEMPOTENCY_KEY_REUSED`; no modifica el estado financiero ni reemplaza el resultado original. |

Se conservan también los rechazos definitivos de negocio. Por ejemplo, si una solicitud fue rechazada por fondos insuficientes, repetir la misma clave devuelve ese rechazo; para volver a intentar después de cambiar el estado, el cliente crea una nueva intención y una nueva clave.

Los errores de formato o autenticación que ocurren antes de reconocer una instrucción válida no reservan la clave.

## Persistencia y transacción

V4 usa una tabla `transfer_idempotency` con estas columnas obligatorias: `customer_id UUID`, `operation_type` (en V4, `TRANSFER`), `idempotency_key UUID`, `request_hash BYTEA` de 32 bytes, `http_status SMALLINT`, `response_body JSONB`, `transfer_id UUID` nullable y `created_at TIMESTAMPTZ`. La clave primaria puede ser un identificador técnico adicional; la restricción única obligatoria es `(customer_id, operation_type, idempotency_key)`.

El hash se calcula sobre los campos de negocio normalizados y serializados de forma canónica. La respuesta HTTP original, incluido su código de estado y cuerpo, se conserva para repetirla exactamente. `response_body` no contiene secretos ni credenciales.

La creación de la transferencia, sus movimientos y su resultado idempotente se confirman juntos. Un rechazo definitivo de negocio conserva su respuesta idempotente sin crear una transferencia ni movimientos. Un error de formato o autenticación no reserva la clave. Un fallo técnico antes del commit revierte también el registro idempotente.

No se debe confirmar una clave como exitosa antes de confirmar los movimientos, ni confirmar los movimientos sin conservar el resultado asociado. Un rollback elimina ambos.

Si dos solicitudes simultáneas intentan insertar el mismo ámbito y clave, la unicidad de la base de datos permite un solo resultado. La solicitud duplicada espera la resolución de la primera y luego devuelve su respuesta si la huella coincide; si no coincide, devuelve conflicto sin alterar el primer resultado.

V4 mantiene los resultados durante el mismo ciclo de vida que el historial financiero; no los expira automáticamente. Expirar una clave de una transferencia antigua podría convertir un reintento tardío en un nuevo movimiento.

## Errores frecuentes

- Generar una clave nueva en cada reintento.
- Usar la clave para autenticar al cliente.
- Aceptar una misma clave con un cuerpo diferente.
- Guardar el resultado idempotente fuera de la transacción financiera.
- Reejecutar una solicitud con resultado desconocido y una nueva clave.
- Borrar claves antes que el historial al que protegen.
