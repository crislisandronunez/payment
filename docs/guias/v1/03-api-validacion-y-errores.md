# Guía V1.3 — API, validación y errores

## Objetivo

Definir un contrato claro entre quien solicita una operación y Playment, separando la validación de la solicitud de las reglas del dominio.

## Contrato HTTP de V1

Esta guía define el contrato de la API y sus resultados. En V1 se implementan y prueban unitariamente los casos de uso de Application. La ejecución end-to-end de transferencias, saldos e historial con estado durable se realiza desde V2, cuando existe persistencia. No se usa un repositorio en memoria para anticiparla.

Las rutas de V1 tienen el prefijo `/api/v1`. La identidad del cliente se obtiene del principal establecido por el servidor; nunca se acepta un `customerId` enviado en el cuerpo como prueba de identidad. Mientras V1 todavía no tenga el mecanismo de autenticación de V3, el perfil aislado de pruebas usa un adaptador que obtiene el principal de `X-Test-Customer-Id`. Ese adaptador solo puede habilitarse con el perfil `test`; fuera de él la cabecera se ignora y no se permite suplantar identidades.

### Crear una transferencia

`POST /api/v1/transfers`

```json
{
  "sourceAccountId": "550e8400-e29b-41d4-a716-446655440000",
  "destinationAccountId": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
  "amount": "12.50"
}
```

`amount` es una cadena decimal positiva con exactamente dos posiciones decimales. El separador es un punto; no se aceptan separadores de miles, signo positivo, espacios, ceros iniciales ni valores con más de dos posiciones decimales. No se envía moneda ni saldo en la solicitud.

Una operación completada responde `201 Created`, incluye `Location: /api/v1/transfers/{transferId}` y un cuerpo con `transferId` (UUID), `status: "COMPLETED"`, `sourceAccountId` (UUID), `destinationAccountId` (UUID), `amount` (cadena decimal con dos posiciones), `currency` (código de tres letras configurado para V1) y `createdAt` (fecha RFC 3339 en UTC). No se devuelven saldos como parte de esta respuesta.

`GET /api/v1/transfers/{transferId}` devuelve esos mismos datos solo al principal que sea propietario de la cuenta de origen o destino. Para un identificador inexistente o una transferencia en la que el principal no participa, responde `404 ACCOUNT_NOT_AVAILABLE`.

### Consultar saldo e historial

- `GET /api/v1/accounts/{accountId}/balance` devuelve `accountId` (UUID), `currency`, `balance` (cadena decimal no negativa con dos posiciones) y `asOf` (fecha RFC 3339 en UTC).
- `GET /api/v1/accounts/{accountId}/movements?limit=50&cursor={cursor}` devuelve `items` y `nextCursor`. Cada item incluye `movementId` (UUID), `transferId` (UUID), `accountId` (UUID), `direction` (`DEBIT` o `CREDIT`), `amount` (cadena decimal positiva con dos posiciones), `currency` y `createdAt` (fecha RFC 3339 en UTC). Los movimientos se ordenan por `createdAt` descendente y, en empate, `movementId` descendente. `limit` tiene valor predeterminado 50 y acepta de 1 a 100; el cursor opaco codifica la última pareja de ordenación y se omite para la primera página.

Ambas rutas solo devuelven datos de una cuenta del principal autenticado. La identidad no se toma de parámetros ni del cuerpo.

### Respuestas de error

Todos los errores usan `Content-Type: application/json` y el mismo formato: `code` (string estable), `message` (texto seguro para el cliente) y `correlationId` (UUID). El cuerpo no contiene detalles internos.

| HTTP | `code` | Uso |
|---|---|---|
| `400` | `INVALID_REQUEST` | JSON mal formado, campos requeridos ausentes, importe que no sea una cadena decimal canónica positiva con exactamente dos posiciones, cursor inválido o `limit` fuera de rango. |
| `401` | `UNAUTHENTICATED` | No hay un principal autenticado. |
| `404` | `ACCOUNT_NOT_AVAILABLE` | La cuenta no existe o no pertenece al principal, o la transferencia no existe/no involucra al principal; no se revela cuál de las condiciones ocurrió. |
| `409` | `INSUFFICIENT_FUNDS` | El origen no tiene saldo suficiente. |
| `422` | `SAME_ACCOUNT` | Origen y destino son la misma cuenta. |
| `503` | `SERVICE_UNAVAILABLE` | No se pudo confirmar el resultado por una falla técnica. El resultado puede ser desconocido si la conexión se perdió durante el commit; el cliente consulta el historial y no reintenta automáticamente en V1. |
| `500` | `INTERNAL_ERROR` | Error técnico inesperado; la respuesta no incluye detalles internos y no afirma que la transferencia se completó. |

Una transferencia rechazada no devuelve `201` ni un `transferId` de operación completada. La API no afirma que hubo movimiento si no se confirmaron ambos lados.

## Dos niveles de validación

**Validación de entrada:** comprueba que la solicitud pueda interpretarse. Por ejemplo, que estén presentes los campos requeridos y que el importe tenga el formato esperado.

**Validación de negocio:** comprueba que la operación esté permitida. Por ejemplo, que las cuentas existan, que el solicitante sea propietario del origen y que haya saldo suficiente.

Una solicitud puede pasar la validación de formato y aun así ser rechazada por una regla de negocio.

## Resultados de V1

Como mínimo, el contrato debe distinguir:

- transferencia completada;
- importe inválido;
- origen o destino inexistente;
- origen y destino iguales;
- solicitante no autorizado para usar la cuenta de origen;
- saldo insuficiente.

El mapeo HTTP queda fijado en la tabla anterior. No se debe devolver éxito ante un rechazo ni usar un mensaje ambiguo que haga pensar que el dinero se movió.

## Orden conceptual

La operación primero interpreta la solicitud; luego comprueba las reglas de negocio y, solo si todas se cumplen, registra la transferencia y sus movimientos juntos. La implementación debe preservar ese resultado incluso si se produce un error durante el proceso.

En V1 no existe una clave de idempotencia: dos solicitudes iguales son dos instrucciones distintas. Por eso el contrato debe advertir que un cliente no reintente automáticamente una operación cuyo resultado desconoce. La protección para reintentos se estudia en V4.

## Errores frecuentes

- Confiar únicamente en validaciones del cliente.
- Mezclar errores de formato con rechazos de negocio.
- Responder éxito antes de confirmar el resultado completo.
- Exponer detalles internos o información de otra cuenta al responder.
- Dejar sin documentar si una solicitud puede repetirse con seguridad.
