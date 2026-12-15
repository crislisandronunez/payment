# Guía V3.1 — Autenticación, credenciales y sesiones

## Objetivo

Distinguir quién realiza una solicitud y mantener credenciales de forma que una filtración de datos no revele directamente las contraseñas ni permita reutilizar tokens revocados.

## Autenticación y autorización

- **Autenticación:** comprueba la identidad presentada por el cliente.
- **Autorización:** decide si esa identidad puede realizar una acción sobre un recurso.

Iniciar sesión correctamente no implica tener acceso a todas las cuentas. Cada solicitud privada vuelve a pasar por controles de autorización, descritos en la guía V3.2.

## Contraseñas

Las contraseñas no se cifran para poder recuperarlas: se almacenan como hashes de contraseña. V3 elige **Argon2id**, con parámetros configurados mediante una biblioteca mantenida y adecuados para el entorno de ejecución.

No implementes algoritmos criptográficos propios. La biblioteca debe generar y almacenar la sal junto con el hash codificado. Al autenticar, se verifica la contraseña mediante la función de verificación de la biblioteca, no comparando texto ni hash manualmente.

La entrada de contraseña se acepta solo durante registro e inicio de sesión. Nunca se persiste ni se incluye en logs, telemetría o mensajes de error. Se permite una longitud suficiente para contraseñas generadas por gestores; no se imponen reglas arbitrarias de composición.

El correo se normaliza quitando espacios externos y convirtiéndolo a minúsculas antes de verificar unicidad. No se eliminan puntos ni sufijos `+` porque esas reglas dependen del proveedor y podrían combinar direcciones distintas.

## Sesiones opacas

V3 usa un token opaco de portador:

1. El servidor genera 32 bytes aleatorios con un generador criptográfico seguro y los codifica como Base64 URL-safe sin padding.
2. Entrega el valor al cliente una sola vez por un canal HTTPS.
3. Persiste solamente el SHA-256 del token, asociado al cliente y a su expiración.
4. En cada solicitud, valida el token, su expiración y su revocación.
5. Al cerrar sesión, revoca el registro; no basta con que el cliente borre el token localmente.

Un token opaco no expone atributos del cliente en su contenido y permite revocación inmediata consultando el estado de la sesión. El costo es consultar y mantener ese estado en el servidor.

El cliente envía el token en la cabecera `Authorization: Bearer`. No se envía en URL, parámetros de consulta ni cuerpo de logs. Como el token es una credencial de portador, quien lo obtiene puede usarlo hasta su expiración o revocación.

El contrato HTTP de registro, login y logout, incluidos los códigos de respuesta y los nombres de campos, está fijado en la guía V3.2.

## Limitación de intentos

En V3 se permiten hasta 5 intentos de login fallidos desde una misma IP dentro de una ventana móvil de 5 minutos. Al alcanzar el límite, se rechazan nuevos intentos desde esa IP durante 1 minuto. El límite opera por instancia; no existe coordinación entre varias instancias en esta versión.

No se bloquea permanentemente una cuenta por intentos fallidos. Si la aplicación está detrás de un proxy, solo se confía en la IP reenviada por proxies configurados explícitamente; una cabecera enviada directamente por el cliente no define su identidad de red.

## Vigencia

La sesión dura como máximo 30 minutos y no se renueva en V3. La expiración se verifica en el servidor; no se confía en la hora ni en el estado que declare el cliente.

## Errores frecuentes

- Guardar contraseñas en texto claro o con un hash rápido genérico.
- Crear tokens predecibles o reutilizar IDs de clientes como tokens.
- Guardar el token sin hash en la base de datos.
- No validar expiración o revocación en cada solicitud.
- Incluir tokens o contraseñas en logs de depuración.
- Considerar autenticado al cliente solo porque conoce un identificador de cuenta.
