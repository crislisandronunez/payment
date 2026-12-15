# Guía V3.3 — Protección de datos, secretos y auditoría

## Objetivo

Reducir la exposición de información sensible y conservar evidencia útil para investigar eventos de seguridad sin crear una segunda fuente de filtraciones.

## Minimización de datos

Playment usa clientes sintéticos. V3 conserva solo lo necesario para autenticar y relacionar al cliente con su billetera: correo normalizado, hash de contraseña y datos de sesión. No recopila tarjetas, documentos de identidad ni datos bancarios reales.

Clasifica como secretos:

- contraseñas;
- hash de contraseña;
- token de sesión, incluso después de su emisión;
- valores de configuración que permiten firmar, cifrar o conectarse a servicios.

No deben aparecer en logs, errores, datos de prueba compartidos o capturas de pantalla.

## Gestión de secretos

Los secretos de configuración se inyectan en tiempo de ejecución mediante configuración local no versionada o un gestor de secretos. No se escriben en el repositorio, archivos de ejemplo reales ni argumentos que puedan quedar en logs de procesos.

Los valores de ejemplo deben ser claramente ficticios y no reutilizables. La aplicación falla de forma explícita si falta un secreto requerido; no debe sustituirlo silenciosamente por un valor conocido.

## Auditoría frente a logs

La auditoría registra hechos de seguridad relevantes: evento, fecha, resultado e identidad disponible. Puede incluir un identificador de correlación, pero no la contraseña, el token, su hash ni el cuerpo completo de autenticación.

La auditoría no reemplaza el ledger financiero:

- el ledger registra movimientos monetarios y es inmutable;
- la auditoría registra eventos de acceso y seguridad;
- ambos tienen permisos y propósito distintos.

Los registros deben permitir investigar accesos denegados y autenticaciones fallidas sin filtrar si una dirección de correo existe.

## Límites y respuestas

Aplica límites a intentos de autenticación. Los mensajes de error deben ser genéricos y las respuestas no deben incluir datos personales o financieros de otros clientes.

El manejo de errores no registra cuerpos sensibles. La información técnica necesaria para diagnóstico se separa de la respuesta pública y se redacta antes de persistirla.

## Seguridad de dependencias

Usa bibliotecas de seguridad mantenidas, fija versiones de dependencias según las prácticas del proyecto y revisa avisos de vulnerabilidades. No implementes primitivas criptográficas ni algoritmos de contraseña propios.
