# Guía V2.3 — Integridad, migraciones e índices

## Objetivo

Proteger los datos persistidos, evolucionar el esquema de forma reproducible y dar soporte a las consultas de V2.

## Integridad referencial y reglas locales

Usa:

- claves primarias para identificar filas;
- claves foráneas para impedir relaciones huérfanas;
- `NOT NULL` para campos obligatorios;
- `CHECK` para reglas de una fila, como importe positivo o cuentas distintas;
- `UNIQUE` para evitar duplicados dentro del alcance definido.

Las transferencias y los movimientos tienen valor histórico. Evita borrados en cascada desde clientes o cuentas que eliminarían evidencia financiera. En V2, una cuenta con movimientos no se elimina físicamente.

Las restricciones de una fila no validan por sí solas un total entre varias filas. La operación que crea transferencia, débito y crédito debe agruparse en la transacción de V2; su coherencia se comprueba también con pruebas.

## Migraciones versionadas

Una migración describe un cambio pequeño y ordenado del esquema. Se conserva en el repositorio y se ejecuta igual en desarrollo, pruebas y despliegues.

Buenas prácticas:

- aplicar cambios mediante nuevas migraciones, no editar manualmente bases de datos activas;
- probar la creación del esquema desde cero;
- probar la secuencia completa de migraciones;
- mantener los cambios de datos y de esquema explícitos;
- no asumir que revertir una migración destructiva siempre recupera los datos.

V2 parte de un esquema nuevo para Playment y versiona desde el primer cambio. La compatibilidad compleja entre versiones desplegadas y migraciones sin interrupción se estudiará al tratar operación y despliegue.

## Índices

Un índice puede ayudar a localizar filas por clave o a ordenar consultas frecuentes. Para V2, justifica los índices por operaciones documentadas: cuentas por cliente y movimientos por cuenta y fecha.

Los índices ocupan espacio y hacen más costosas las escrituras. No agregues índices a todas las columnas por costumbre. La medición de planes de ejecución y optimización pertenece a V8.

## Consultas del dominio

Para obtener el saldo, suma los movimientos de la cuenta aplicando el signo del débito o crédito. Para consultar el historial, filtra por cuenta y ordena por fecha y un identificador estable, de modo que el orden sea determinista cuando dos movimientos compartan marca temporal.

El diseño de V2 no guarda un saldo materializado. Ese tipo de optimización solo se justifica con mediciones posteriores y debe seguir siendo coherente con el ledger.
