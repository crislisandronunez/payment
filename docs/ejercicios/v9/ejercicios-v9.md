# Ejercicios V9 — Operación, observabilidad y recuperación

Estos ejercicios completan el proyecto integrando V1–V8. Se trabaja solo con fondos, identidades, comercios y proveedores simulados.

## Documentos relacionados

- [Modelo de negocio V9 — Operación, observabilidad y recuperación](../../modelo%20de%20negocio/v9-operacion-observabilidad-y-recuperacion.md)
- [V9.1 — Observabilidad, SLIs y alertas](../../guias/v9/01-observabilidad-slis-y-alertas.md)
- [V9.2 — Despliegue, configuración y apagado seguro](../../guias/v9/02-despliegue-configuracion-y-apagado.md)
- [V9.3 — Backups, restauración y recuperación](../../guias/v9/03-backups-restauracion-y-recuperacion.md)
- [V9.4 — Incidentes y runbooks](../../guias/v9/04-incidentes-y-runbooks.md)

## A. Observabilidad

### Ejercicio 1 — Catálogo de señales

Define logs, métricas y trazas para una transferencia, un pago y una notificación.

**Criterios de validación:** cada señal tiene propósito; se puede correlacionar el flujo sin registrar contraseñas, tokens, correos ni datos de pago.

### Ejercicio 2 — SLIs y objetivos

Especifica cómo medir éxito de operaciones válidas, errores técnicos, latencia, edad de outbox, DLQ y operaciones desconocidas.

**Criterios de validación:** la disponibilidad usa la población, exclusiones y definición de respuesta buena de la guía V9.1; los `503`, timeouts y `5xx` cuentan como fallas; los rechazos esperados de negocio no cuentan como fallas técnicas.

### Ejercicio 3 — Correlación de extremo a extremo

Propaga un correlation ID desde la solicitud HTTP hasta PostgreSQL, Kafka, consumidor y Payment Simulator.

**Criterios de validación:** se puede reconstruir el flujo; IDs de alta cardinalidad no se usan como etiquetas métricas.

### Ejercicio 4 — Alertas accionables

Configura alertas para outbox antiguo, nueva entrada en DLQ, pool saturado, p95 alto y discrepancia de conciliación.

**Criterios de validación:** cada alerta indica impacto, evidencia y runbook; no se alerta como error una denegación válida de pago.

### Ejercicio 5 — Redacción de datos sensibles

Inspecciona logs y trazas de login, transferencia y pago.

**Criterios de validación:** no aparecen contraseñas, tokens, secretos, PAN, CVV, correos ni payloads sensibles.

## B. Despliegue

### Ejercicio 6 — Configuración por entorno

Define configuración de desarrollo y pruebas para PostgreSQL, Redis, Kafka y simuladores.

**Criterios de validación:** no hay secretos en el repositorio; una variable requerida ausente produce un error explícito al iniciar.

### Ejercicio 7 — Health checks degradados

Prueba liveness y readiness con PostgreSQL, Redis, Kafka y proveedor caídos en combinaciones distintas.

**Criterios de validación:** PostgreSQL afecta readiness de operaciones persistentes; Redis/Kafka no reinician el proceso ni hacen fallar innecesariamente toda la API; pagos no muestran éxito si el proveedor no responde.

### Ejercicio 8 — Migración compatible

Diseña un cambio de esquema con estrategia expand/contract y simula rollback de aplicación.

**Criterios de validación:** la versión anterior puede operar durante la etapa compatible; los datos confirmados no se revierten automáticamente.

### Ejercicio 9 — Apagado durante trabajo

Detén el servicio durante una transferencia activa y durante un procesamiento Kafka.

**Criterios de validación:** la transferencia termina completa o se revierte; el offset se confirma después del efecto local; el outbox pendiente se conserva.

## C. Backup y recuperación

### Ejercicio 10 — Backup verificable

Genera un backup completo y WAL, valida checksum, cifrado, ubicación independiente y retención.

**Criterios de validación:** los artefactos cumplen la política; se comprueba retraso de archivado ≤2 minutos y se demuestra que pueden leerse, no solo que se crearon.

### Ejercicio 11 — Restaurar a un punto en el tiempo

Restaura la base a un momento anterior a una transferencia y mide la edad de la última transacción confirmada recuperada. Luego reproduce los eventos desde el inicio de la retención de Kafka.

**Criterios de validación:** el RPO real no supera 5 minutos; la transferencia no queda parcial; se verifica la suma y el ledger; inbox evita duplicar efectos anteriores al punto recuperado y se recrean los efectos posteriores.

### Ejercicio 12 — Medir RTO

Cronometra desde declarar una pérdida total de base hasta que la API central está validada y vuelve a aceptar operaciones persistentes.

**Criterios de validación:** RTO ≤ 30 minutos; incluye restauración, validación de datos y reapertura controlada.

### Ejercicio 13 — Recuperación con Redis vacío

Restaura PostgreSQL, elimina Redis y vuelve a consultar saldos.

**Criterios de validación:** las lecturas se reconstruyen desde el ledger y los saldos no dependen de la caché anterior.

### Ejercicio 14 — Kafka y offsets

Restaura PostgreSQL y reproduce eventos retenidos de Kafka, incluyendo eventos ya procesados antes del punto de restauración.

**Criterios de validación:** inbox e idempotencia evitan efectos financieros o notificaciones duplicadas; los contadores de `consumer_delivery_attempts` y las marcas de DLQ se comprueban contra inbox y mensajes retenidos; offsets y estado local quedan coherentes antes de reanudar consumidores.

## D. Incidentes

### Ejercicio 15 — Proveedor caído

Simula fallas sostenidas, circuit breaker abierto y pagos con resultado desconocido.

**Criterios de validación:** las transferencias no relacionadas continúan; no se inventa éxito; pagos desconocidos se consultan y concilian antes de reintentar.

### Ejercicio 16 — Kafka caído

Mantén el broker detenido mientras se completan transferencias y pagos, luego restáuralo.

**Criterios de validación:** operaciones financieras confirmadas permanecen; outbox se publica y notificaciones se recuperan sin duplicados.

### Ejercicio 17 — Discrepancia de liquidación

Importa un settlement report con una línea faltante y un importe incorrecto.

**Criterios de validación:** se abren casos; el lote no se marca liquidado; la resolución deja evidencia sin editar el registro original.

## E. Entrega final del curso

### Ejercicio 18 — Simulacro integral

Ejecuta una operación completa durante una prueba que incluya carga V8, caída temporal de Redis y Kafka, respuesta incierta del proveedor, alerta, recuperación y conciliación.

**Criterios de validación:** los límites V8 quedan medidos; no hay violaciones financieras; el runbook se puede seguir; RPO/RTO se registran; notificaciones y eventos se recuperan idempotentemente; los comandos de pago `IN_PROGRESS` se concilian usando su referencia externa existente sin crear una segunda operación.

### Ejercicio 19 — Paquete de entrega

Prepara la entrega final con documentación, diagrama de dependencias, métricas y resultados, runbooks y evidencia del simulacro de restauración.

**Criterios de validación:** otra persona puede entender el alcance, ejecutar el laboratorio, diagnosticar fallas y explicar qué capacidades no están preparadas para dinero real.

## Autoevaluación final

Deberías poder explicar cómo se sigue una operación de extremo a extremo, cómo se distingue falla de resultado desconocido, cómo se recuperan datos y eventos, qué límites tienen los SLO del laboratorio y por qué Playment no es un sistema apto para pagos reales.
