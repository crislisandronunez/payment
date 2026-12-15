# Modelo de negocio — V3: Seguridad y control de acceso

**Versión:** 3.0  
**Base:** Modelo de negocio V2 — Persistencia confiable

## 1. Propósito

Permitir que cada cliente se identifique de forma segura y limitar las operaciones y consultas a los recursos que le pertenecen. V3 agrega identidad autenticada y controles de acceso al servicio de billetera.

V3 no cambia las reglas financieras de V1 ni la persistencia de V2. Añade controles para que solo una persona autenticada y autorizada pueda invocar las operaciones correspondientes.

## 2. Alcance

V3 permite:

- Registrar un cliente con un correo electrónico normalizado y una contraseña.
- Iniciar sesión y obtener una sesión temporal para usar la API.
- Cerrar sesión y revocar la sesión actual.
- Consultar y operar únicamente sobre la billetera propia.
- Registrar eventos relevantes de seguridad sin almacenar credenciales ni tokens en claro.
- Limitar intentos repetidos de autenticación.

La billetera sigue usando la moneda única de V1 y las operaciones siguen persistiendo según V2. En V2, las operaciones monetarias se procesan secuencialmente.

## 3. Actores y datos de identidad

- **Cliente:** persona simulada que registra sus credenciales y accede a su propia billetera.
- **Sistema Playment:** autentica al cliente, establece su identidad para cada solicitud y aplica las reglas de autorización.
- **Fuente de fondos simulada:** cuenta interna no accesible desde las operaciones de clientes.

La información de identidad de V3 se limita a un correo electrónico y un hash de contraseña. El proyecto usa únicamente datos sintéticos; no procesa identidades ni datos personales reales.

## 4. Reglas de autenticación

1. El correo se normaliza quitando espacios externos y convirtiéndolo a minúsculas; no se aplican reglas específicas de proveedores de correo. El valor normalizado es único dentro del sistema.
2. La contraseña nunca se guarda ni se registra en texto claro; se conserva solamente un hash generado con un algoritmo adaptativo de contraseña.
3. Las respuestas de inicio de sesión no revelan si el correo existe o si la contraseña fue la incorrecta.
4. Una autenticación válida entrega un token opaco de sesión, generado con aleatoriedad criptográfica.
5. El token tiene una vigencia máxima de 30 minutos. No hay renovación automática en V3.
6. La base de datos conserva solo el hash del token, el cliente asociado, su fecha de expiración y su revocación, si corresponde.
7. El cierre de sesión revoca el token actual. Un token vencido o revocado no autentica solicitudes.
8. Desde una misma dirección IP se permiten hasta 5 intentos fallidos de inicio de sesión en una ventana móvil de 5 minutos. Al alcanzar el límite, los intentos desde esa IP se rechazan durante 1 minuto. El límite se aplica por instancia y no bloquea permanentemente una cuenta.

## 5. Reglas de autorización

1. Las operaciones privadas requieren una sesión vigente.
2. La identidad del cliente se obtiene de la sesión validada, nunca de un `customerId` enviado por el solicitante para declarar quién es.
3. El cliente solo puede consultar su cuenta, saldo e historial, y ordenar transferencias desde su propia cuenta.
4. No se puede transferir desde la billetera de otro cliente.
5. La fuente de fondos simulada no es visible ni operable mediante la API de clientes.
6. La autorización se comprueba en cada solicitud, incluso si el identificador de cuenta está oculto o es difícil de adivinar.
7. Las respuestas no incluyen credenciales, hashes, tokens ni datos de otros clientes.

Si un cliente solicita el recurso de otra persona, el servicio rechaza el acceso sin revelar datos de esa cuenta.

## 6. Reglas de protección y auditoría

- Todo tráfico de autenticación y operaciones privadas se transmite mediante HTTPS fuera del entorno local de desarrollo.
- Contraseñas, hashes de contraseñas y tokens no aparecen en logs, mensajes de error ni datos de auditoría.
- Los errores de autenticación son genéricos y no confirman la existencia de una cuenta.
- Los eventos relevantes —registro, inicio de sesión exitoso o fallido, cierre de sesión y acceso denegado— se registran con fecha, resultado e identidad disponible, evitando secretos.
- Las entradas se validan y las consultas de datos se parametrizan; el cliente no puede enviar campos para asignar roles, titularidad ni privilegios.
- El acceso se deniega por defecto cuando no hay una regla explícita que lo permita.

## 7. Fuera de alcance

V3 no incluye:

- Identidades, bancos, tarjetas o credenciales reales.
- Proveedor externo de identidad, autenticación multifactor o recuperación de contraseña por correo.
- Roles administrativos o interfaces de administración.
- Renovación de sesión, inicio de sesión único o cierre de sesión global.
- Idempotencia o garantías para transferencias concurrentes; corresponden a V4.
- Limitación de tráfico coordinada entre varias instancias; se estudiará al crecer hacia sistemas distribuidos.

## 8. Criterios de aceptación de V3

V3 cumple su modelo cuando:

- Las contraseñas no aparecen en claro en la base de datos, logs ni respuestas.
- Solo una sesión vigente permite acceder a operaciones privadas.
- El cierre de sesión impide volver a usar la sesión revocada.
- Un cliente no puede leer saldo o historial de otra cuenta ni ordenar transferencias desde ella.
- La fuente simulada no es accesible mediante la API de clientes.
- Las fallas de autenticación no revelan si una cuenta existe.
- Los intentos repetidos de inicio de sesión se limitan y los eventos de seguridad quedan auditados sin secretos.
- Las reglas e invariantes financieras de V1 y V2 continúan cumpliéndose.
