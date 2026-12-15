# Guía V9.1 — Observabilidad, SLIs y alertas

## Objetivo

Convertir el comportamiento interno del servicio en señales que permitan detectar y diagnosticar problemas sin exponer información financiera sensible.

## Logs, métricas y trazas

- **Logs:** eventos discretos con timestamp, nivel, servicio, operación, resultado y correlation ID.
- **Métricas:** series numéricas agregadas como latencia, tasa de errores, throughput, conexiones, lag y uso de memoria.
- **Trazas:** recorrido de una solicitud por API, PostgreSQL, Redis, Kafka y proveedor simulado.

Se complementan; un log no reemplaza una métrica y una métrica no explica por sí sola el recorrido de una solicitud.

## Correlación segura

Genera un correlation ID si el cliente no envía uno confiable y propágalo en cabeceras internas y mensajes Kafka. Para investigar una operación puede asociarse el ID de pago o transferencia en logs, pero no se usa como etiqueta de métrica de alta cardinalidad.

No agregues a logs o trazas:

- contraseñas, tokens de sesión o claves idempotentes completas;
- PAN, CVV o tokens de instrumento;
- correo u otros datos personales;
- cuerpos completos de requests o respuestas de proveedor.

Si una clave requiere correlación, almacena una huella redactada y documentada, no el secreto original.

## SLIs y objetivos

V9 mide:

- tasa de operaciones válidas completadas;
- tasa de errores técnicos, separada de rechazos de negocio;
- p95/p99 y throughput de V8;
- edad del evento outbox más antiguo y lag del consumidor;
- cantidad de mensajes en DLQ;
- aciertos, misses y fallback de Redis;
- conexiones activas y espera del pool;
- operaciones de proveedor desconocidas y edad de conciliación;
- heap, GC y saturación de CPU.

Para el objetivo de disponibilidad de V9, una solicitud elegible es una petición a una ruta soportada cuyo formato es válido y cuya autenticación y autorización fueron satisfactorias. Una respuesta buena es una respuesta final que represente éxito o un rechazo de negocio esperado. Errores `5xx`, timeouts y `503 SERVICE_UNAVAILABLE` cuentan como fallas de disponibilidad, aunque sean controlados; errores de formato, autenticación y autorización se reportan aparte y no entran al denominador. La latencia tiene su propio SLI y se contrasta con los límites de V8 para las operaciones cubiertas por ese perfil.

El SLI de disponibilidad es `respuestas buenas / solicitudes elegibles`, en la ventana de 30 minutos posterior al calentamiento y bajo el perfil V8. El objetivo es ≥99,5 %. No cuentes un pago o transferencia rechazado correctamente por una regla de negocio como una falla técnica; tampoco cuentes una indisponibilidad de dependencia como respuesta buena solo porque se informó de forma controlada.

Usa los demás objetivos definidos en el modelo V9. Cada SLI debe declarar ventana, fuente, población y exclusiones; los resultados se separan por ruta y tipo de operación para que una ruta muy frecuente no oculte fallas de otra.

## Alertas

Ejemplos de alertas del laboratorio:

- p95 supera el objetivo de V8 durante 5 minutos;
- errores técnicos superan 1 % durante 5 minutos bajo carga normal;
- outbox más viejo supera 60 segundos con Kafka saludable;
- aparece un mensaje en DLQ;
- existe una discrepancia financiera o un pago desconocido sin resolver;
- pool de PostgreSQL supera 80 % de uso durante 5 minutos;
- se detecta cualquier violación de una invariante financiera.

Cada alerta debe incluir impacto, enlace a la traza o panel y pasos del runbook. La violación financiera y discrepancias se tratan como prioritarias.

## Cardinalidad y costos

No etiquetes métricas por customerId, accountId, paymentId o eventId: la cardinalidad puede crecer sin límite. Usa agregaciones por operación, resultado y dependencia. Conserva IDs de correlación en logs/trazas con acceso controlado.
