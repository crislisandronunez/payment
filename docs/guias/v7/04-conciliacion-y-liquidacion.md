# Guía V7.4 — Conciliación y liquidación simulada

## Objetivo

Comparar los registros de Playment con lo que el proveedor simulado declara haber procesado y liquidado, y gestionar diferencias sin alterar silenciosamente el historial.

## Importar un informe

Cada informe contiene un `reportId`, comercio, ciclo, indicador de completitud y líneas con un `reportLineId` único dentro del informe, más una `externalOperationReference` que puede repetirse en líneas distintas. Cada línea incluye tipo de operación, pago, importe y moneda.

La importación es idempotente por `(reportId, reportLineId)`. Reimportar la misma pareja con el mismo contenido es un no-op; si la misma pareja llega con contenido distinto, se rechaza atómicamente el informe con `409 REPORT_LINE_CONFLICT` y no se sobrescribe ninguna línea guardada. Dos `reportLineId` distintos con la misma `externalOperationReference` se conservan como líneas separadas y se clasifican como duplicado para conciliación.

## Matching

Para cada línea, compara:

- referencia de operación externa;
- tipo (captura o reembolso);
- pago y comercio;
- importe y moneda;
- existencia y resultado confirmado en Playment.

El neto del ciclo es la suma de capturas menos reembolsos. V7 no agrega comisiones ni conversión de moneda.

## Diferencias

Clasifica diferencias como:

- línea duplicada;
- línea del proveedor sin operación local;
- operación local ausente en el informe completo;
- importe o moneda distintos;
- operación externa con resultado aún desconocido.

No clasifiques una operación como ausente si el informe no está marcado completo. Un informe incompleto solo permite comparar las líneas recibidas.

## Resolución

Cada diferencia abre un caso con evidencia, referencias, estado y resolución. Solo un operador de conciliación autenticado, con rol interno de laboratorio, puede resolverlo. Esa capacidad no forma parte de la API pública de clientes. La ruta interna solo se registra con el perfil aislado `test`; fuera de ese perfil no existe. En `test`, el principal de operador se obtiene mediante `X-Test-Operator-Id`, que solo reconoce el ID de operador configurado para el escenario.

La resolución se solicita mediante `POST /internal/test/v1/reconciliation/cases/{caseId}/resolve`, con cuerpo `{ "resolution": "...", "reason": "...", "evidenceReference": "..." }`. Los tres campos son obligatorios, cadenas no vacías; la referencia identifica el informe, la operación o la compensación que sustenta la decisión. Responde `200 OK` con `caseId`, `status: "RESOLVED"` y `resolvedAt`. Un caso inexistente responde `404 CASE_NOT_AVAILABLE`; uno ya resuelto o cuyo lote no admite cambios responde `409 CASE_NOT_OPEN`; una identidad de operador ausente o inválida responde `401 UNAUTHENTICATED`; un cuerpo inválido responde `400 INVALID_REQUEST`. Cada acción registra actor, caso, resolución, motivo, evidencia, fecha y resultado en una auditoría inmutable.

La ruta solo registra la resolución del caso: no crea movimientos ni modifica pagos u operaciones originales. Si hace falta una corrección financiera, primero se registra una operación compensatoria válida y auditada, y su referencia se incluye como evidencia. Corregir los datos de un escenario solo puede afectar fixtures aislados de prueba, nunca los registros financieros persistidos.

Nunca edites ni borres la operación original para “hacerla coincidir”. `SETTLED` significa que el Settlement Simulator registró la confirmación ficticia del proveedor al comercio por el neto conciliado; no es un payout de Playment ni un asiento en el ledger de billeteras. Solo se marca después de conciliar todas las líneas, cerrar los casos y registrar una referencia de liquidación única.

## Límites

La conciliación de V7 no accede a extractos bancarios reales, no ordena pagos reales y no garantiza que un proveedor externo real haya transferido fondos. Su objetivo es practicar matching, detección de discrepancias y tratamiento consistente del historial.
