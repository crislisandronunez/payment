# Modelo de negocio — V5: Pagos y simulador de proveedor

**Versión:** 5.0  
**Base:** Modelo de negocio V4 — Idempotencia y concurrencia

## 1. Propósito

Ampliar Playment para representar pagos a comercios mediante un proveedor de pago ficticio. V5 permite practicar el ciclo de vida de un pago —autorización, captura, cancelación y reembolso— sin conectarse a una red financiera real.

Los pagos son un flujo separado de las transferencias entre billeteras. V5 no debita ni acredita el saldo interno de un cliente.

## 2. Alcance

V5 añade:

- Comercios simulados configurados para escenarios educativos.
- Creación de un pago por un cliente autenticado, usando un token de instrumento de pago ficticio.
- Autorización del pago por el proveedor simulado.
- Captura total de un pago autorizado.
- Cancelación de una autorización antes de capturarla.
- Reembolsos totales o parciales de un pago capturado.
- Registro persistente del pago y de cada operación de su ciclo de vida.
- Respuestas controladas del simulador: aprobación, rechazo y falla técnica antes de procesar.
- Uso de idempotencia de V4 para crear pagos y para cada comando de pago.

## 3. Actores y componentes

- **Cliente:** inicia un pago a un comercio simulado desde una sesión autenticada.
- **Comercio simulado:** destino de la compra, cargado como dato de prueba. Un actor interno de simulación puede solicitar captura, cancelación o reembolso.
- **Playment:** valida el pago, conserva su estado e invoca al proveedor simulado.
- **Payment Simulator:** emula un proveedor externo. Devuelve resultados predeterminados y mantiene referencias ficticias de las operaciones; no mueve dinero real ni procesa números de tarjeta.

Las acciones de control del comercio simulado están disponibles únicamente en el entorno de pruebas/desarrollo y no forman parte de la API pública de clientes.

## 4. Datos del pago

Un pago conserva como mínimo:

- identificador propio;
- cliente y comercio asociados;
- importe positivo en la moneda única de V1, representado con escala 2 conforme a la guía V1.2;
- estado actual;
- referencia ficticia del proveedor, si se generó;
- fecha de creación y de cada cambio de estado;
- historial de operaciones de autorización, captura, cancelación o reembolso;
- identificadores de idempotencia necesarios para reproducir los resultados.

El instrumento se representa mediante un token ficticio provisto por el simulador. No se almacenan ni aceptan números de tarjeta, códigos de seguridad, datos bancarios o credenciales reales.

## 5. Ciclo de vida y reglas de negocio

Los estados de un pago son:

| Estado | Significado |
|---|---|
| `CREATED` | Pago registrado, antes de obtener resultado de autorización. Estado transitorio del flujo síncrono. |
| `AUTHORIZED` | El simulador aprobó y reservó el importe solicitado. Todavía no fue capturado. |
| `DECLINED` | El simulador rechazó la autorización. Estado terminal. |
| `FAILED` | La autorización falló técnicamente antes de que el simulador procesara el pago. Estado terminal para ese intento. |
| `CAPTURED` | Se capturó el importe total autorizado. |
| `VOIDED` | Se canceló una autorización antes de capturarla. Estado terminal. |
| `PARTIALLY_REFUNDED` | Se reembolsó una parte del importe capturado. |
| `REFUNDED` | Se reembolsó la totalidad del importe capturado. Estado terminal. |

Transiciones permitidas:

- `CREATED` → `AUTHORIZED`, `DECLINED` o `FAILED`.
- `AUTHORIZED` → `CAPTURED` o `VOIDED`.
- `CAPTURED` → `PARTIALLY_REFUNDED` o `REFUNDED`.
- `PARTIALLY_REFUNDED` → `PARTIALLY_REFUNDED` o `REFUNDED`, mientras quede importe reembolsable.

Reglas:

1. El cliente autenticado solo puede crear pagos propios y consultar su historial de pagos.
2. Todo pago tiene un comercio simulado, importe positivo y moneda única configurada.
3. La solicitud de creación requiere una clave de idempotencia de V4. La misma clave y los mismos datos devuelven el mismo pago; la misma clave con datos diferentes se rechaza.
4. Una aprobación produce `AUTHORIZED`; una denegación produce `DECLINED`.
5. Si el simulador falla antes de procesar la autorización, el pago queda `FAILED` y no hay autorización ficticia activa.
6. La captura es total: solo se puede capturar el importe completo autorizado y una sola vez.
7. Una autorización puede cancelarse solo antes de ser capturada. Un pago `VOIDED` no puede capturarse.
8. Solo se puede reembolsar un pago `CAPTURED` o `PARTIALLY_REFUNDED`.
9. Se permiten reembolsos parciales. La suma de reembolsos nunca puede superar el importe capturado; todos los importes respetan la escala 2 y la validación monetaria de V1.2.
10. Una falla técnica del simulador antes de procesar captura, cancelación o reembolso no cambia el estado financiero actual del pago.
11. Cada comando de pago tiene su propia clave de idempotencia. Repetir el mismo comando devuelve el resultado original; cambiar su contenido con la misma clave genera conflicto.
12. Las operaciones de pago y sus cambios persistentes de estado se registran en el almacén persistente definido por V2. No se editan ni eliminan operaciones ya registradas.
13. La captura, autorización y reembolso no alteran los saldos de billeteras de V1. El registro de liquidación entre proveedor y comercio se estudiará en V7.

## 6. Función del Payment Simulator

El simulador permite probar el comportamiento de Playment ante respuestas controladas del proveedor sin conectarse a un servicio real. Cada escenario indica el resultado esperado del proveedor:

- `APPROVE`: autoriza la operación solicitada.
- `DECLINE`: rechaza la autorización como decisión de negocio.
- `TECHNICAL_FAILURE_BEFORE_PROCESSING`: devuelve un error técnico garantizando que esa operación no produjo efecto en el simulador.

El resultado del escenario se selecciona mediante tokens de instrumento ficticios o configuración exclusiva de pruebas, nunca mediante datos de tarjeta reales. Las referencias generadas por el simulador son identificadores sintéticos.

## 7. Uso de idempotencia y concurrencia de V4

V5 extiende la idempotencia de V4 a las acciones `CREATE_PAYMENT`, `CAPTURE`, `VOID` y `REFUND`. Cada intención que envía un actor conserva su propia clave de solicitud, resultado y huella. Repetir esa intención usa la misma clave; una nueva acción de negocio utiliza una clave nueva.

La clave de solicitud pertenece al límite Playment-cliente y se identifica por actor autenticado, tipo de comando y clave. Es distinta de la identidad idempotente interna que Playment envía al Payment Simulator. Para cada operación externa, Playment genera y persiste una referencia estable antes de enviarla; todas las retransmisiones técnicas, consultas de estado y conciliaciones de esa misma operación usan esa referencia. No se envía al proveedor la clave del cliente ni se genera una referencia nueva por cada intento de red.

Una falla confirmada antes de que el simulador procese la operación deja esa intención sin efecto. Si el cliente decide iniciar un nuevo intento de negocio, usa una clave de solicitud nueva; una retransmisión técnica de una operación ya aceptada por Playment conserva la referencia externa original. Los resultados desconocidos se resuelven en V7, no iniciando una operación nueva.

Los cambios concurrentes sobre un mismo pago se serializan y validan contra el estado persistido. Antes de llamar al proveedor, Playment registra una única operación externa en curso para ese pago; mientras exista, no acepta otra transición. Por ejemplo, captura y cancelación simultáneas no pueden completarse ambas para la misma autorización. Si el resultado queda desconocido, la operación permanece en curso hasta la resolución de V7.

## 8. Límites de V5

V5 no incluye:

- Proveedor, instrumento, comercio o fondos reales.
- PAN, CVV, cuentas bancarias ni datos de autenticación de pago reales.
- Capturas parciales, pagos divididos, comisiones o conversión de moneda.
- Liquidación de fondos al comercio ni conciliación con extractos del proveedor.
- Webhooks, colas, procesamiento asíncrono o eventos internos.
- Reintentos automáticos, circuit breaker o resolución de un resultado desconocido después de que el proveedor haya procesado la operación.
- Garantía ante una caída entre el efecto del proveedor y la persistencia local; esa ventana y su recuperación se estudian en V7.

## 9. Criterios de aceptación de V5

V5 cumple su modelo cuando:

- El pago sigue las transiciones permitidas y rechaza las no permitidas.
- Solo una sesión autorizada puede iniciar o consultar sus propios pagos.
- Un pago aprobado puede capturarse una sola vez; una autorización no capturada puede anularse.
- Los reembolsos parciales o totales no superan el importe capturado.
- Las respuestas de idempotencia reproducen el resultado sin duplicar operaciones.
- No hay más de una operación externa en curso por pago; solicitudes repetidas o concurrentes no envían una segunda operación y un resultado desconocido bloquea transiciones incompatibles hasta resolverse.
- Las fallas técnicas garantizadas antes del procesamiento no crean efectos en el simulador ni avanzan el estado del pago.
- Las operaciones de pago no alteran los saldos ni el ledger de billeteras.
- No se guardan ni registran datos de pago reales o tokens de sesión.
