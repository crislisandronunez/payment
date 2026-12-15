# Guía V3.2 — Autorización y seguridad de API

## Objetivo

Aplicar el principio de mínimo privilegio a las cuentas y operaciones financieras expuestas por la API.

## Contrato HTTP de identidad

Las rutas de V3 conservan el prefijo `/api/v1`. Los cuerpos usan JSON (`Content-Type: application/json`); los errores usan el formato común `code`, `message` y `correlationId` definido en V1.3.

### Registrar un cliente

`POST /api/v1/auth/register`

```json
{
  "email": "ana@example.test",
  "password": "una-frase-de-prueba"
}
```

La respuesta es `201 Created` con `customerId` y `accountId`. El registro del cliente y la creación de su única cuenta se confirman juntos. El cuerpo nunca devuelve la contraseña ni su hash. Un correo normalizado que ya existe devuelve `409 EMAIL_UNAVAILABLE`; un cuerpo inválido devuelve `400 INVALID_REQUEST`. El registro no inicia una sesión automáticamente.

### Iniciar sesión

`POST /api/v1/auth/login`

```json
{
  "email": "ana@example.test",
  "password": "una-frase-de-prueba"
}
```

Una autenticación correcta responde `200 OK` con `accessToken`, `tokenType: "Bearer"` y `expiresAt` en UTC. El token se entrega una sola vez y dura como máximo 30 minutos. Correo inexistente y contraseña incorrecta responden el mismo `401 INVALID_CREDENTIALS`, con el mismo mensaje público. Una solicitud mal formada devuelve `400 INVALID_REQUEST`; la limitación activa devuelve `429 LOGIN_RATE_LIMITED`.

### Cerrar sesión

`POST /api/v1/auth/logout` requiere `Authorization: Bearer <accessToken>`. Al revocar la sesión responde `204 No Content` y no devuelve cuerpo. Un token ausente, inválido, expirado o revocado responde `401 UNAUTHENTICATED`.

Las rutas privadas requieren el mismo encabezado Bearer. La cabecera `X-Test-Customer-Id` de V1 solo se acepta en el perfil aislado `test` y no reemplaza la autenticación de V3.

## Denegar por defecto

Las rutas privadas requieren una sesión válida. El cliente autenticado se representa mediante una identidad de confianza construida por el servidor, no por campos del cuerpo de la solicitud.

Para cada recurso solicitado, comprueba que pertenece al cliente autenticado. No basta con ocultar IDs, usar UUIDs o verificar la sesión una sola vez. Este control previene el acceso inseguro a objetos (IDOR/BOLA), un riesgo frecuente en APIs.

La autorización debe aplicarse a:

- consulta de saldo;
- consulta de movimientos;
- selección de cuenta de origen;
- solicitud de transferencia;
- cualquier recurso devuelto por identificador.

La fuente simulada pertenece al sistema y no debe aparecer en respuestas de clientes ni poder seleccionarse como origen o destino desde sus operaciones.

## Validación de entrada

Valida tipo, formato, longitud, rango y campos permitidos en el límite de la API. Rechaza campos desconocidos que pudieran cambiar titularidad, identidad, saldo, rol o estado.

La validación de API no reemplaza las reglas de dominio de V1 ni las restricciones de base de datos de V2. Las tres capas tienen objetivos distintos.

## Consultas seguras y errores

Construye consultas parametrizadas mediante las herramientas de acceso a datos; no concatena entradas del cliente en SQL. No devuelvas trazas, consultas, rutas internas, hashes ni detalles del servidor.

Las respuestas no deben revelar la existencia de cuentas ajenas. Para un recurso no propio, el contrato de V3 devuelve una respuesta de recurso no disponible sin exponer su contenido.

## Transporte y cliente

El token se transmite solamente mediante HTTPS y la cabecera `Authorization`. Si se agrega un cliente web, configura orígenes CORS explícitos y no uses una configuración comodín con credenciales.

V3 no usa cookies de autenticación. Si una versión futura cambia a cookies, deberá incorporar defensas CSRF adecuadas y revisar el modelo de almacenamiento del token.

## Límites de frecuencia

Los intentos de inicio de sesión se limitan para dificultar la adivinación automatizada. El límite no debe revelar si el correo está registrado ni permitir que un tercero bloquee indefinidamente una cuenta con intentos dirigidos.

V3 protege el endpoint de autenticación dentro de una instancia. La coordinación de límites entre varias instancias queda fuera de esta versión.

La política V3 permite 5 fallos desde una IP en 5 minutos y luego aplica 1 minuto de espera. No bloquees indefinidamente una cuenta por intentos dirigidos. Si hay un proxy, deriva la IP solo de proxies de confianza configurados por el servicio.
