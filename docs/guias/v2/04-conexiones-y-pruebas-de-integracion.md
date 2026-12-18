# Guía V2.4 — Conexiones y pruebas de integración

## Objetivo

Usar conexiones de base de datos de forma acotada y comprobar el comportamiento real de PostgreSQL mediante pruebas de integración, además de las pruebas unitarias.

## Pool de conexiones

Abrir una conexión tiene un costo; el pool permite reutilizar un número limitado de conexiones. Cada operación obtiene una conexión, ejecuta su trabajo y la devuelve al pool.

- Mantén las transacciones breves.
- No retengas una conexión mientras esperas trabajo ajeno a la base de datos.
- No abras una conexión nueva por cada consulta sin control.
- Trata el tamaño del pool como un límite de capacidad, no como una forma de aumentar el rendimiento sin medición.
- Si el pool se agota, la aplicación debe mostrar una falla controlada, no acumular espera ilimitada.

La relación entre pools, carga y cuellos de botella se profundizará en V8.

## Pruebas de integración

Las pruebas unitarias siguen siendo útiles para reglas de dominio. Para verificar transacciones, restricciones, migraciones y consultas, las pruebas de integración deben ejecutarse contra PostgreSQL con un esquema equivalente al de la aplicación.

Una base en memoria puede comportarse distinto en tipos, restricciones, SQL, transacciones y niveles de aislamiento. No la uses como única evidencia de que el modelo relacional funciona en PostgreSQL.

Casos de integración esenciales:

- aplicar todas las migraciones a una base vacía;
- persistir y recuperar clientes, cuentas, transferencias y movimientos;
- comprobar que una falla intermedia revierte la operación;
- comprobar claves foráneas, restricciones de importe y protección del historial;
- reiniciar el servicio y verificar que los datos siguen disponibles.

Cada prueba debe preparar sus datos y limpiar o aislar su estado para que una ejecución no dependa de otra.

## Límites de esta guía

Las pruebas de concurrencia y de carreras corresponden a V4. Las copias de seguridad, restauración operativa y recuperación ante desastres corresponden a V9.
