# Guía V9.4 — Incidentes y runbooks

## Objetivo

Convertir señales de monitoreo en acciones repetibles para contener y resolver incidentes sin agravar un problema financiero.

## Ciclo de incidente

1. Detectar mediante alerta o reporte.
2. Evaluar impacto: operaciones nuevas, operaciones inciertas, notificaciones y datos.
3. Contener sin inventar éxito: deshabilitar temporalmente la capacidad afectada o aplicar circuit breaker.
4. Diagnosticar con correlation IDs, métricas, trazas y estado de dependencias.
5. Recuperar siguiendo el runbook y preservando idempotencia.
6. Verificar invariantes y conciliación.
7. Registrar causa, impacto, línea de tiempo y acciones preventivas.

## Contenido mínimo de un runbook

- síntoma y señal que dispara la alerta;
- alcance e impacto posible;
- consultas seguras de diagnóstico;
- acciones permitidas y acciones prohibidas;
- procedimiento de recuperación y condición para detenerlo;
- verificación financiera posterior;
- escalamiento y evidencia a conservar.

## Runbooks V9 requeridos

- PostgreSQL no disponible o pool agotado.
- Kafka caído y outbox acumulándose.
- Redis caído con fallback a PostgreSQL.
- proveedor simulado con circuit breaker abierto o pagos desconocidos.
- mensaje en DLQ o consumidor retrasado.
- discrepancia en settlement report.
- restauración de backup y recuperación de offsets.
- p95/p99 o memoria fuera de objetivos V8.

## Acciones financieras seguras

No repitas un comando con una clave nueva para “ver si ahora funciona”. No edites pagos o movimientos para ocultar una diferencia. Usa la clave existente para consultar el resultado, reconcilia con el proveedor y registra ajustes mediante operaciones compensatorias auditadas.

Después de un incidente, confirma que los estados locales y externos coincidan o que cada diferencia tenga un caso de conciliación abierto.

Para un evento venenoso, conserva sin confirmar el offset de origen, corrige la causa, reinicia de forma controlada el contador persistido de intentos y reanuda la partición. No borres la copia diagnóstica de DLQ; verifica el efecto local y la inbox antes de confirmar el offset.

## Revisión posterior

La revisión busca mejorar el sistema, no asignar culpa. Identifica qué señal faltó, qué runbook fue insuficiente y cómo prevenir una repetición. Actualiza el material operativo en una versión documental posterior si cambia su alcance.
