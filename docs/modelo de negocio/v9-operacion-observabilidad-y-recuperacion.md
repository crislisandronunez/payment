# Modelo de negocio — V9: Operación, observabilidad y recuperación

**Versión:** 9.0  
**Base:** Modelo de negocio V8 — Rendimiento, caché y cuellos de botella

## 1. Propósito

Definir cómo operar, diagnosticar y recuperar Playment como proyecto final de curso. V9 cierra la evolución documental con observabilidad, despliegues controlados, procedimientos ante incidentes y recuperación de datos.

Playment continúa siendo un laboratorio educativo: ningún SLO de esta versión convierte el sistema en un procesador de pagos real.

## 2. Alcance

V9 añade:

- Logs estructurados, métricas y trazas correlacionadas entre la API, el almacén persistente, la caché, el servicio de mensajería y los simuladores.
- Indicadores y objetivos operativos medibles, con alertas y runbooks.
- Health checks de vida y disponibilidad que contemplan dependencias degradadas.
- Configuración por entorno, secretos fuera del repositorio y apagado ordenado.
- Migraciones y despliegues con una secuencia segura y recuperable.
- Backups, restauración a un punto en el tiempo y simulacros de recuperación con criterios de consistencia entre base de datos y eventos.
- Procedimientos para recuperar el servicio y verificar el ledger, los eventos pendientes, la deduplicación de consumidores, la caché y las notificaciones.

## 3. Indicadores operativos del laboratorio

En un entorno de referencia con dependencias saludables y el perfil de V8, medido durante 30 minutos después del calentamiento:

- **Corrección financiera:** cero saldos negativos, movimientos desparejados, duplicados por reintento o cambios no auditados.
- **Disponibilidad de la API central:** al menos 99,5 % de las solicitudes elegibles son respuestas buenas según la definición de la guía V9.1; una respuesta `503`, timeout o error `5xx` cuenta como no disponible, aunque sea controlada.
- **Latencia y carga:** se mantienen los objetivos p95/p99 definidos en V8.
- **Publicación de eventos:** con el servicio de mensajería saludable, la antigüedad del evento pendiente más viejo permanece por debajo de 60 segundos.
- **Notificaciones:** con mensajería y consumidores saludables, el 99 % de los eventos se refleja en la bandeja dentro de 60 segundos.
- **Recuperación de base de datos:** RPO máximo de 5 minutos y RTO máximo de 30 minutos en el simulacro definido para V9.

Estos son objetivos de aprendizaje medidos en un entorno reproducible, no compromisos de disponibilidad de producción.

## 4. Observabilidad y privacidad

1. Las solicitudes tienen un identificador de correlación propagado por la API, el almacén persistente, el servicio de mensajería y el proveedor simulado.
2. Los logs estructurados describen acciones, resultados y errores sin incluir contraseñas, tokens, datos de tarjeta, correos ni cuerpos sensibles.
3. Las métricas permiten distinguir errores técnicos de rechazos válidos de negocio.
4. Las trazas muestran duración y fallos por dependencia sin usar credenciales ni datos personales como atributos.
5. Las métricas no usan IDs de cliente, cuenta, pago o evento como etiquetas de alta cardinalidad.
6. Las alertas tienen una condición, impacto y runbook asociado; no se alerta solo por cada error individual recuperable.

## 5. Salud y degradación

- **Liveness:** informa si el proceso puede continuar ejecutándose; no reinicia el servicio por una dependencia secundaria caída.
- **Readiness:** requiere que el almacén persistente esté disponible y utilizable para aceptar operaciones.
- La caché puede estar caída sin impedir transferencias; las lecturas recurren al almacén persistente.
- El servicio de mensajería puede estar caído sin revertir cambios financieros; los eventos pendientes se publican al recuperarse.
- El proveedor de pago puede estar indisponible mientras las operaciones que no lo necesitan continúan. Los pagos afectados informan indisponibilidad o resultado incierto según V7.

Una dependencia degradada no debe producir una respuesta de éxito falsa ni volver indisponible innecesariamente toda la API.

## 6. Backups y recuperación

- Los backups del almacén persistente se cifran, se guardan fuera del host y se retienen al menos 7 días; la frecuencia y el mecanismo de captura de cambios se fijan en la guía V9.3.
- Cada release ejecuta una prueba de restauración y valida que el backup pueda abrirse y recuperar el esquema y los datos.
- La captura continua de cambios, su monitoreo y el procedimiento de recuperación se definen en la guía V9.3. El simulacro debe demostrar RPO ≤ 5 minutos medido sobre los datos confirmados y RTO ≤ 30 minutos hasta que el servicio central vuelva a aceptar operaciones.
- La caché es descartable y se reconstruye desde el almacén persistente.
- El servicio de mensajería no reemplaza el backup de datos financieros. Después de restaurar, se revisan outbox, inbox, `consumer_delivery_attempts` y las copias de DLQ; los consumidores se reanudan desde un punto coherente o se reproducen con deduplicación, según el procedimiento V9.3.
- Toda restauración verifica invariantes de ledger, transferencias, pagos, lotes de conciliación y referencias de idempotencia; los comandos y operaciones que siguen `IN_PROGRESS` se consultan y resuelven según V7 antes de reabrir pagos.

## 7. Despliegue y operación

- La configuración cambia por entorno sin alterar reglas del negocio.
- Los secretos se entregan en tiempo de ejecución y no se versionan.
- Los cambios de esquema se hacen mediante migraciones compatibles y ordenadas; un rollback de aplicación no revierte datos automáticamente.
- El apagado ordenado deja de aceptar trabajo nuevo, permite finalizar o revertir transacciones locales y detiene consumidores después de confirmar efectos y offsets.
- La caché puede limpiarse durante un despliegue; los saldos se recalculan desde el ledger persistido.
- Un runbook describe detección, diagnóstico, contención, recuperación y verificación posterior.

## 8. Límites de V9

V9 no incluye:

- Operación de dinero real, disponibilidad contractual ni certificación regulatoria.
- Multi-región, failover automático de base de datos o alta disponibilidad de nivel productivo.
- Datos personales o instrumentos de pago reales.
- SLOs legales o comerciales aplicables a una entidad financiera real.

## 9. Criterios de aceptación de V9

V9 cumple su modelo cuando:

- Logs, métricas y trazas permiten seguir una operación de extremo a extremo sin revelar secretos.
- Las alertas distinguen problemas de API, base de datos, publicación de eventos, caché, proveedor y conciliación.
- La caída de la caché o del servicio de mensajería degrada solo las capacidades correspondientes.
- El apagado y despliegue no dejan transacciones financieras ni mensajes confirmados a medias.
- Un backup restaurado cumple el RPO/RTO del laboratorio y conserva las invariantes financieras.
- El estado de reintentos, la inbox, los offsets y la evidencia de DLQ quedan coherentes antes de reanudar consumidores.
- La caché se reconstruye, los eventos se reprocesan sin efectos duplicados y las operaciones desconocidas se reconcilian antes de reabrir pagos.
- Los runbooks se prueban mediante ejercicios de incidente y recuperación.
