# Guía V6.1 — Eventos y contratos

## Objetivo

Modelar hechos de negocio que ya ocurrieron y definir contratos estables para que otros procesos puedan reaccionar sin acoplarse a llamadas síncronas.

## Comando y evento

- Un **comando** solicita que el sistema haga algo: `CapturePayment`.
- Un **evento** afirma que algo ya ocurrió: `PaymentCaptured`.

El comando puede rechazarse. Un evento publicado describe un cambio confirmado y no se modifica retroactivamente. No publiques `PaymentCaptured` antes de que el pago quede capturado en la fuente de verdad.

## Eventos V6

- `WalletTransferCompleted`: transferencia completada con origen, destino, importe y moneda.
- `PaymentStateChanged`: pago y estado nuevo, importe original del pago, importe de la operación que causó el cambio y moneda; los importes usan escala 2 según V1.2 y la versión del cambio está en `aggregateVersion`.

Un rechazo de transferencia que no crea una entidad de transferencia no genera un evento de transferencia completada. Los resultados persistidos del ciclo de pago sí pueden producir `PaymentStateChanged`.

## Sobre del evento

Los mensajes usan JSON UTF-8 y el siguiente sobre obligatorio:

- `eventId`: UUID string único para deduplicación.
- `eventType`: `WalletTransferCompleted` o `PaymentStateChanged`.
- `schemaVersion`: entero; comienza en `1`.
- `aggregateId`: UUID string de la transferencia o el pago.
- `aggregateVersion`: entero positivo, secuencial por agregado y por evento publicado, comenzando en `1`. No representa cambios internos que no publican evento.
- `occurredAt`: fecha RFC 3339 en UTC, tomada al confirmar el cambio.
- `payload`: objeto con el esquema específico definido abajo.

### `WalletTransferCompleted`

`aggregateId` es igual a `payload.transferId` y `aggregateVersion` es `1`.

```json
{
  "transferId": "550e8400-e29b-41d4-a716-446655440000",
  "sourceAccountId": "550e8400-e29b-41d4-a716-446655440001",
  "destinationAccountId": "550e8400-e29b-41d4-a716-446655440002",
  "amount": "12.50",
  "currency": "USD"
}
```

### `PaymentStateChanged`

`aggregateId` es igual a `payload.paymentId`. `aggregateVersion` aumenta en uno por cada evento `PaymentStateChanged` del pago. V6 no emite evento por el estado transitorio `CREATED`; emite uno por cada operación de pago confirmada que cambia el agregado. Esto incluye cada reembolso parcial: dos reembolsos sucesivos pueden producir dos eventos con `status: "PARTIALLY_REFUNDED"`, pero con `operationId`, `operationAmount` y `aggregateVersion` distintos. Un comando rechazado que no cambia el agregado no produce evento.

```json
{
  "paymentId": "550e8400-e29b-41d4-a716-446655440003",
  "operationId": "550e8400-e29b-41d4-a716-446655440004",
  "status": "PARTIALLY_REFUNDED",
  "paymentAmount": "100.00",
  "operationAmount": "25.00",
  "currency": "USD"
}
```

`paymentAmount` es siempre el importe original del pago. `operationAmount` es el importe del comando persistido que causó esta transición: autorización intentada, captura, importe liberado por void o importe de ese reembolso individual. En un reembolso parcial no representa el acumulado reembolsado. `operationId` identifica el registro interno de esa operación en Playment, no la referencia externa del proveedor.

Todos los importes son cadenas decimales canónicas con exactamente dos posiciones, según V1.2. `USD` es solo un valor ilustrativo; los códigos de moneda son los tres caracteres configurados para el sistema. Los consumidores obtienen el destinatario de la notificación desde el pago persistido; el evento no incluye correo ni datos personales.

No uses el tiempo de llegada al broker como sustituto del orden de negocio. La versión del agregado permite detectar duplicados, retrasos y saltos.

## Versionar contratos

Los consumidores dependen del contrato, no de clases internas de la aplicación. Los cambios compatibles pueden añadir campos opcionales con valores definidos; cambios incompatibles requieren una versión de esquema o evento nueva y una transición coordinada de consumidores.

No publiques entidades completas ni serialices directamente objetos internos: eso filtra datos y acopla el contrato a la implementación.

## Minimización

Incluye solo IDs y datos necesarios para la notificación. No publiques correo, contraseña, token de sesión, token de instrumento ni datos bancarios. Un consumidor que requiera información adicional debe obtenerla mediante un acceso autorizado a la fuente correspondiente.
