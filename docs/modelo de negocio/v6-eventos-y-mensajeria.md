# Modelo de negocio — V6: Eventos y mensajería

**Versión:** 6.0  
**Base:** Modelo de negocio V5 — Pagos y simulador de proveedor

## 1. Propósito

Agregar procesamiento asíncrono para informar cambios financieros y generar notificaciones internas. V6 introduce eventos de dominio y un servicio de mensajería sin dividir Playment en microservicios: sigue habiendo un único servicio de negocio.

Las transferencias y los cambios de estado de pago continúan confirmándose de manera síncrona en el almacén persistente. Las notificaciones se procesan después y no determinan si una operación financiera fue aceptada.

## 2. Alcance

V6 añade:

- Eventos internos para transferencias completadas y cambios persistidos de estado de pago.
- Publicación durable de eventos de negocio después de confirmar el cambio financiero.
- Un consumidor asíncrono que crea notificaciones en una bandeja interna del cliente.
- Una bandeja de notificaciones consultable por el cliente autenticado.
- Efectos de consumidor sin duplicación observable ante mensajes repetidos.
- Manejo de reintentos y mensajes que no pueden procesarse.

El proveedor simulado de V5 continúa respondiendo de forma síncrona. V6 no incorpora webhooks externos.

## 3. Eventos de negocio

V6 publica eventos solo cuando el cambio de negocio correspondiente quedó confirmado:

- `WalletTransferCompleted`
- `PaymentStateChanged`, con el estado resultante (`AUTHORIZED`, `DECLINED`, `FAILED`, `CAPTURED`, `VOIDED`, `PARTIALLY_REFUNDED` o `REFUNDED`)

Cada evento incluye un identificador único, tipo y versión de esquema, identificador y versión del agregado, fecha de ocurrencia y los datos mínimos requeridos por los consumidores. Los eventos no contienen contraseñas, tokens, números de tarjeta, datos bancarios, correos ni cuerpos completos de solicitudes.

Las solicitudes rechazadas antes de crear una transferencia no generan `WalletTransferCompleted`. Un rechazo o falla de pago puede generar `PaymentStateChanged` si el resultado y la operación quedaron persistidos según V5. Se publica un evento por cada operación confirmada que cambia el agregado de pago, incluso si un reembolso parcial deja el mismo valor de `status`; el evento identifica la operación concreta. Un comando rechazado sin cambio persistido no genera evento.

## 4. Reglas de publicación

1. El cambio financiero confirmado conserva de forma durable la intención de publicar su evento.
2. El evento solo se publica después de confirmar el cambio financiero.
3. Si el servicio de mensajería no está disponible, la transferencia o el pago ya confirmados no se revierten; el evento permanece pendiente y se publica al recuperarse el servicio.
4. La publicación puede repetirse. Los consumidores deben reconocer duplicados sin repetir sus efectos.
5. No se promete entrega exactamente una vez de extremo a extremo.
6. Los eventos de un mismo pago se publican en orden de versión del agregado; los detalles de particionado y orden del broker se fijan en las guías V6.
7. El evento representa un hecho que ya ocurrió; no es una orden para ejecutar de nuevo la operación financiera.

## 5. Bandeja de notificaciones

- El consumidor de notificaciones crea una notificación interna por destinatario y evento relevante.
- Una transferencia completada puede generar una notificación para cada cliente titular de las cuentas involucradas.
- Un cambio de estado de pago genera una notificación para el cliente propietario del pago.
- Cada operación confirmada de reembolso parcial genera su propio evento y notificación aunque el estado siga siendo `PARTIALLY_REFUNDED`.
- Cada notificación se asocia a su `eventId` y destinatario para evitar duplicados.
- El consumidor confirma la entrega solo después de guardar su efecto y la evidencia de deduplicación de forma atómica.
- Las notificaciones pueden llegar con demora si el broker o el consumidor no están disponibles; esa demora no cambia el resultado financiero.
- En V6 la notificación es una bandeja interna. No se envían correos, SMS ni notificaciones push.

## 6. Reintentos y mensajes no procesables

- El publicador reintenta errores temporales y conserva el evento pendiente mientras no se publique.
- Un consumidor realiza hasta cinco intentos por ciclo de reproceso; el contador persiste entre reinicios y reasignaciones. Si todos fallan, publica una copia diagnóstica en DLQ y pausa la partición de origen; corregida la causa, una acción controlada reinicia el contador y el evento se reprocesa desde su offset original antes de que avance esa partición.
- Un mensaje apartado no revierte ni altera la operación financiera original.
- El reproceso conserva el `eventId`; los consumidores siguen aplicando deduplicación. Otras particiones pueden avanzar, pero no se garantiza avance para otros agregados de la partición pausada.

## 7. Límites de V6

V6 no incluye:

- Proveedor de pagos asíncrono, webhooks entrantes ni estado financiero basado en eventos externos.
- Sagas, conciliación con extractos o resolución de resultados externos desconocidos; corresponden a V7.
- Reintentos automáticos de operaciones financieras.
- Garantía exactamente una vez entre el almacén persistente, el servicio de mensajería y los consumidores.
- Envío real de notificaciones por correo, SMS o push.
- Más de un microservicio de negocio.

## 8. Criterios de aceptación de V6

V6 cumple su modelo cuando:

- Un cambio financiero confirmado conserva durablemente su evento antes de responder éxito.
- Una falla al publicar no pierde el evento ni revierte la operación financiera.
- Una caída después de publicar puede generar duplicados, pero no notificaciones duplicadas.
- Un consumidor guarda su efecto y la evidencia de deduplicación antes de confirmar la entrega.
- Cada reembolso parcial confirmado produce su evento propio, con operación y versión distinguibles aunque se repita el mismo estado.
- Eventos del mismo pago se procesan en orden de versión.
- Un evento que falla cinco veces queda disponible para análisis y reproceso desde el offset original sin cambiar el resultado financiero; la partición no avanza mientras ese evento siga sin procesar.
- Los clientes solo consultan sus propias notificaciones.
- Los eventos no exponen credenciales ni datos de pago sensibles.
