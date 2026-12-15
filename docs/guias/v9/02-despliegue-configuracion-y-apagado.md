# Guía V9.2 — Despliegue, configuración y apagado seguro

## Objetivo

Desplegar cambios de aplicación y esquema con configuración explícita, sin dejar transacciones financieras o mensajes en estados ambiguos.

## Configuración por entorno

La aplicación obtiene URLs, límites y secretos desde configuración externa. Los valores de desarrollo, pruebas y despliegue se separan. No se incluyen credenciales reales en el repositorio ni se sustituyen silenciosamente valores faltantes por defaults inseguros.

Valida la configuración al iniciar y falla explícitamente si falta un valor requerido o no es válido. Los logs de inicio no imprimen secretos.

## Migraciones compatibles

Para un cambio de esquema que no pueda aplicarse de una vez:

1. Expandir: agregar estructuras compatibles con el código actual.
2. Desplegar código que pueda leer/escribir el esquema anterior y el nuevo.
3. Migrar datos y verificar invariantes.
4. Cambiar lecturas/escrituras al formato nuevo.
5. Contraer: eliminar estructuras antiguas solo después de comprobar que ya no se usan.

No des por hecho que revertir el binario revierte una migración o datos financieros.

## Health checks

- Liveness verifica que el proceso responde y no está bloqueado irrecuperablemente.
- Readiness verifica PostgreSQL y el esquema requerido para operaciones persistentes.
- Redis, Kafka y proveedor se reportan como dependencias separadas; su indisponibilidad no hace fallar liveness ni necesariamente readiness global.

Los clientes y orquestadores deben poder distinguir un proceso vivo de uno listo para aceptar una operación concreta.

## Apagado ordenado

1. Dejar de aceptar nuevas solicitudes.
2. Permitir que transacciones locales activas terminen o se reviertan.
3. Detener la obtención de mensajes nuevos.
4. Finalizar el procesamiento actual y confirmar offsets solo después del commit local.
5. Dejar eventos no publicados en outbox para el siguiente inicio.
6. Cerrar conexiones y recursos de forma controlada.

No marques un evento como procesado antes de guardar su efecto.

## Despliegue y rollback

Despliega una versión compatible con el esquema actual y verifica health, métricas de error y logs antes de continuar. Si se revierte la aplicación, conserva los datos y migraciones ya confirmados; una migración inversa destructiva requiere un plan separado y backup comprobado.
