# Modelo de negocio — V7: Sistemas distribuidos, resiliencia y conciliación

**Versión:** 7.0  
**Base:** Modelo de negocio V6 — Eventos y mensajería

## 1. Propósito

Ampliar Playment para representar fallos entre el servicio, su almacenamiento persistente, el servicio de mensajería y el proveedor de pago simulado. V7 modela resultados externos inciertos, recuperación resiliente y conciliación de operaciones y liquidaciones.

Todos los proveedores, informes, comercios y fondos continúan siendo simulados. No se conecta a servicios ni se mueve dinero real.

## 2. Alcance

V7 añade:

- Operaciones de proveedor cuyo resultado puede ser desconocido para Playment.
- Un flujo orquestado de checkout que autoriza y captura un pago.
- Compensación explícita de una autorización cuando una captura falla definitivamente.
- Consulta del estado de una operación y resolución de resultados inciertos.
- Timeouts, reintentos seguros, circuit breaker y bulkhead frente al proveedor.
- Informes de liquidación simulados por comercio y ciclo.
- Conciliación de líneas reportadas por el proveedor con las operaciones persistidas.
- Casos de conciliación para faltantes, duplicados y diferencias.
- Rol interno de operador de conciliación para resolver casos únicamente en el laboratorio.
- Estado simulado de liquidación al comercio una vez conciliado el lote.

## 3. Sistemas y fuentes de verdad

- **Playment:** fuente de verdad persistida de clientes, transferencias, pagos, comandos, estados confirmados y casos de conciliación.
- **Servicio de mensajería:** distribuye los eventos internos de V6; su entrega es eventual y no sustituye al estado financiero persistido.
- **Payment Simulator:** representa el estado que el proveedor simulado conoce de autorizaciones, capturas, voids y reembolsos.
- **Settlement Simulator:** genera informes y referencias ficticios de liquidación del proveedor al comercio.
- **Operador de conciliación:** rol interno introducido en V7, separado del cliente y disponible solo en el perfil de laboratorio. La autenticación de pruebas y la ruta interna de resolución se definen en la guía V7.4. No forma parte de la API pública ni habilita acceso a dinero real.

El almacén persistente de Playment y el proveedor simulado no comparten una transacción atómica. Cada frontera tiene su propio estado y se reconcilia mediante referencias e informes.

## 4. Operaciones externas inciertas

Una operación de proveedor conserva su identificador, tipo, pago, importe, referencia externa y resultado conocido por Playment. La clave de solicitud del actor y la referencia idempotente externa son identificadores distintos: la primera identifica el comando recibido por Playment; la segunda identifica una operación concreta ante el proveedor.

Resultados posibles de una operación:

- **Confirmada:** el proveedor declara que la ejecutó.
- **Rechazada:** el proveedor devuelve una decisión definitiva de negocio.
- **Falla sin efecto:** el proveedor garantiza que no procesó la operación.
- **Resultado desconocido:** Playment no recibió una respuesta concluyente y el proveedor pudo haberla procesado.

Reglas:

1. Playment persiste la intención y genera una referencia externa estable antes de invocar al proveedor.
2. Un timeout no equivale a rechazo ni a falla sin efecto.
3. Ante resultado desconocido, el pago conserva su último estado confirmado y queda marcado para conciliación.
4. Mientras haya una operación desconocida para el pago, no se acepta otra transición que pueda duplicar o contradecir esa operación.
5. Playment consulta el estado usando la misma referencia idempotente externa y utiliza el informe final del proveedor para resolverla.
6. No se vuelve a enviar una operación desconocida con una referencia externa nueva.
7. Una operación confirmada o confirmada como no procesada se aplica como máximo una vez al estado local y a los eventos de V6.
8. La ausencia de una operación en un informe incompleto no demuestra que no haya ocurrido. Solo un informe marcado completo puede evidenciar una operación faltante.
9. Repetir un comando aceptado con la misma clave de solicitud devuelve el mismo workflow y su estado actual; no inicia una segunda operación externa.
10. Si el circuit breaker está abierto o el bulkhead está lleno antes de aceptar el comando, no se acepta el comando ni se reserva la clave de solicitud.

## 5. Flujo orquestado de checkout

El checkout V7 coordina autorización y captura:

1. Crear el pago y persistir la intención.
2. Solicitar autorización al proveedor simulado.
3. Si la autorización se confirma, solicitar captura total.
4. Si captura se confirma, completar el flujo como `CAPTURED`.
5. Si captura falla definitivamente y el proveedor confirma que no la procesó, solicitar el void de la autorización como compensación.
6. Si cualquier operación queda con resultado desconocido, pausar el flujo y marcarlo para conciliación; no iniciar compensación ni otra operación incompatible.
7. Registrar cada paso y resultado antes de continuar el flujo.

El estado de cada pago sigue las transiciones V5. El flujo conserva además su propio estado: `RUNNING`, `COMPLETED`, `COMPENSATED` o `RECONCILIATION_REQUIRED`. Cada llamada externa conserva su propia referencia idempotente interna durante reintentos y consultas; esa referencia no es la clave proporcionada por el cliente.

Un void compensa una autorización aún no capturada. Un reembolso es una nueva operación posterior a una captura, no una reversión técnica ni un rollback.

## 6. Resiliencia

- Una falla del proveedor no se presenta como éxito ni como rechazo de negocio.
- Las operaciones con resultado definitivamente no procesado pueden reintentarse conservando la misma referencia idempotente externa; la clave de solicitud del actor no se usa como referencia del proveedor.
- Las respuestas de negocio `DECLINE` no se reintentan automáticamente.
- Las operaciones de resultado desconocido se consultan o concilian; no se reenvían a ciegas.
- Un circuit breaker abierto impide iniciar una llamada nueva y devuelve una respuesta explícita de indisponibilidad, sin registrar efecto del proveedor.
- Un bulkhead limita las llamadas simultáneas al proveedor; el exceso falla antes de enviar la operación.
- Los límites base para timeout, reintentos, circuit breaker y bulkhead están fijados en la guía V7.3 y son comprobables en pruebas.
- Los eventos financieros confirmados se publican mediante el mecanismo durable de V6, incluso si el servicio de mensajería o el proveedor están temporalmente indisponibles.

## 7. Conciliación y liquidación simulada

El Settlement Simulator genera un informe por comercio y ciclo, con líneas para capturas y reembolsos. Cada línea tiene un `reportLineId` único dentro del informe, separado de la referencia externa de operación, e incluye tipo, pago, comercio, importe y moneda. La referencia externa puede repetirse entre líneas para que la conciliación detecte duplicados. V7 no aplica comisiones ni conversión de moneda.

Estados de un lote de conciliación:

- `IMPORTED`: informe recibido y registrado.
- `RECONCILIATION_REQUIRED`: existe una o más diferencias sin resolver.
- `RECONCILED`: todas las líneas coinciden o las diferencias se resolvieron explícitamente.
- `SETTLED`: el Settlement Simulator registra que el proveedor ficticio liquidó al comercio el neto conciliado.

La conciliación compara:

- operaciones internas esperadas frente a las líneas reportadas;
- referencia externa, tipo de operación, pago, comercio, importe y moneda;
- total neto del lote (capturas menos reembolsos).

Las líneas pueden quedar coincidentes, duplicadas, faltantes o con diferencias. Una discrepancia abre un caso de conciliación; no cambia silenciosamente el pago, el ledger ni el resultado original. Una corrección requiere una acción explícita, auditada y vinculada al caso. La idempotencia de importación usa `reportId` y `reportLineId`; dos líneas con IDs distintos y la misma referencia externa se conservan para detectar duplicados.

`SETTLED` representa exclusivamente la confirmación simulada de un pago del proveedor al comercio por el neto conciliado (capturas menos reembolsos). No representa un pago de Playment, no genera un asiento de billetera ni crea una nueva operación financiera en el ledger. Solo se puede marcar así un lote completamente conciliado y sin casos abiertos; el simulador devuelve una referencia de liquidación única y la acción es idempotente. No se genera un pago bancario real.

## 8. Consistencia y datos

- Cada cambio local confirmado conserva su atomicidad dentro del almacén persistente; no existe una transacción global con el proveedor.
- El estado de Playment y el del proveedor pueden diferir temporalmente; la diferencia se representa explícitamente y se resuelve por consulta o conciliación.
- Los cambios confirmados conservan su evento y se propagan con las garantías de entrega de V6.
- Los casos, informes y operaciones previas se conservan; no se corrigen editando el historial original.
- El mismo informe o evento puede recibirse varias veces y debe procesarse idempotentemente.

## 9. Límites de V7

V7 no incluye:

- Proveedor financiero o liquidación real.
- Pagos con tarjetas o datos personales reales.
- Múltiples monedas, comisiones, pagos divididos o capturas parciales.
- Despliegue distribuido entre regiones.
- Escalado, caché y optimización de cuello de botella; corresponden a V8.
- Backups y recuperación ante desastres como proceso operativo completo; corresponden a V9.

## 10. Criterios de aceptación de V7

V7 cumple su modelo cuando:

- Un timeout posterior al envío no se representa como rechazo ni provoca una segunda operación con otra clave.
- Un resultado desconocido bloquea transiciones incompatibles hasta resolverse.
- El checkout compensa una autorización solo después de confirmar que la captura no tuvo efecto.
- Las llamadas al proveedor tienen límites explícitos y no usan fallback de éxito.
- Reintentos seguros conservan la referencia idempotente externa; un circuit breaker abierto no envía llamadas nuevas.
- Los informes se importan idempotentemente y cada discrepancia crea un caso trazable.
- Una liquidación simulada ocurre solo para lotes conciliados.
- Solo el operador interno autenticado puede resolver casos; cada resolución queda auditada y no altera registros originales.
- Los resultados de pago, los saldos de billetera y los eventos de V6 permanecen coherentes.
