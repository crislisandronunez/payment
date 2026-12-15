# Ejercicios V3 — Seguridad y control de acceso

Estos ejercicios aplican V3 sobre la persistencia de V2 y las reglas financieras de V1. Usa exclusivamente clientes y datos sintéticos.

## Documentos relacionados

- [Modelo de negocio V3 — Seguridad y control de acceso](../../modelo%20de%20negocio/v3-seguridad-y-control-de-acceso.md)
- [V3.1 — Autenticación, credenciales y sesiones](../../guias/v3/01-autenticacion-credenciales-y-sesiones.md)
- [V3.2 — Autorización y seguridad de API](../../guias/v3/02-autorizacion-y-seguridad-de-api.md)
- [V3.3 — Protección de datos, secretos y auditoría](../../guias/v3/03-datos-secretos-y-auditoria.md)
- [V3.4 — Modelado de amenazas y pruebas de seguridad](../../guias/v3/04-amenazas-y-pruebas-de-seguridad.md)

## A. Identidad y sesiones

### Ejercicio 1 — Activos y límites de confianza

Dibuja el flujo de registro, inicio de sesión, consulta de saldo y transferencia. Marca los activos sensibles y los límites de confianza.

**Criterios de validación:** aparecen credenciales, token de sesión, datos financieros, API y base de datos; se identifican amenazas plausibles en cada límite.

### Ejercicio 2 — Modelo de credenciales

Define los datos que se guardan al registrar un cliente y explica cómo se verifica una contraseña en el login.

**Criterios de validación:** no se guarda la contraseña en claro; se usa Argon2id mediante una biblioteca mantenida; el correo se normaliza y es único.

### Ejercicio 3 — Ciclo de vida de una sesión

Describe generación, entrega, almacenamiento, presentación, expiración y revocación del token opaco.

**Criterios de validación:** el token usa aleatoriedad criptográfica; solo se persiste su hash; vence a los 30 minutos; al cerrar sesión deja de autenticar inmediatamente.

### Ejercicio 4 — Implementar las respuestas de login

Implementa las respuestas de registro, login y logout fijadas en la guía V3.2. Comprueba el caso de correo inexistente, contraseña incorrecta, login correcto y limitación activa.

**Criterios de validación:** rutas, códigos HTTP y campos coinciden con la guía; los dos fallos de credenciales comparten código y mensaje; ninguna respuesta expone la contraseña, el hash o el token anterior.

## B. Autorización y API

### Ejercicio 5 — Matriz de acceso

Completa una matriz de decisiones para dos clientes, sus cuentas, la fuente simulada y las operaciones de consulta, historial y transferencia.

**Criterios de validación:** cada cliente solo accede a sus propios recursos; la fuente simulada no se expone; las rutas privadas requieren sesión vigente.

### Ejercicio 6 — Manipulación de identificadores

Un cliente autenticado sustituye el ID de su cuenta por el ID de otra persona al consultar saldo, historial y ordenar una transferencia.

**Criterios de validación:** todas las solicitudes se rechazan sin revelar datos de la otra persona ni crear movimientos.

### Ejercicio 7 — Identidad confiable

Diseña una solicitud que incluya un `customerId` distinto al asociado al token.

**Criterios de validación:** la identidad se deriva de la sesión; el campo enviado por el cliente no puede cambiar titularidad ni permisos.

### Ejercicio 8 — Campos no permitidos

Envía propiedades inesperadas para intentar cambiar el propietario de una cuenta, asignarse privilegios o modificar el saldo.

**Criterios de validación:** los campos no forman parte del contrato aceptado y no cambian datos del dominio.

## C. Datos y auditoría

### Ejercicio 9 — Revisión de filtraciones

Revisa respuestas, logs y auditoría de registro, login, logout y acceso denegado.

**Criterios de validación:** no aparece contraseña, hash, token ni datos financieros de otro cliente; los eventos contienen resultado y fecha útiles para investigar.

### Ejercicio 10 — Secretos de configuración

Define cómo se proveen los secretos necesarios al servicio y prepara una configuración de ejemplo para desarrollo.

**Criterios de validación:** no hay secretos reutilizables en el repositorio; los valores de ejemplo son ficticios; si falta un secreto requerido, el servicio falla explícitamente.

### Ejercicio 11 — Limitación de intentos

Implementa y prueba la política de limitación de V3 usando el origen de red confiable definido en la guía V3.1.

**Criterios de validación:** después de 5 fallos desde una IP dentro de 5 minutos, los intentos se rechazan durante 1 minuto; la respuesta no revela la existencia de la cuenta; la cuenta no queda bloqueada indefinidamente.

## D. Pruebas y revisión de seguridad

### Ejercicio 12 — Sesión revocada

Inicia sesión, accede a un recurso propio, cierra sesión y repite la solicitud con el mismo token.

**Criterios de validación:** la primera solicitud se autoriza; después del logout el token no vuelve a autorizar; no se modifica el estado financiero.

### Ejercicio 13 — Intento de acceso cruzado

Automatiza la matriz de autorización con dos clientes y verifica saldo, historial y transferencias.

**Criterios de validación:** cliente A no puede consultar ni operar la cuenta de B; los intentos denegados no producen transferencias ni movimientos.

### Ejercicio 14 — Revisión de seguridad V1–V3

Revisa el flujo completo desde autenticación hasta persistencia: entradas, permisos, transacción, historial y respuesta.

**Criterios de validación:** cada amenaza identificada tiene un control y una prueba; las reglas financieras de V1 y la atomicidad de V2 siguen vigentes.

## Autoevaluación

Antes de avanzar a V4, deberías poder explicar:

- por qué autenticación y autorización son controles distintos;
- por qué un ID difícil de adivinar no reemplaza la autorización;
- por qué se almacena un hash de contraseña y no la contraseña cifrada;
- qué diferencia hay entre un token opaco y un JWT, y por qué V3 elige revocación en servidor;
- por qué una sesión revocada debe fallar aunque el cliente conserve el token;
- cómo comprobar que un acceso denegado no produjo efectos financieros.
