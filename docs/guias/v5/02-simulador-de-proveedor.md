# Guía V5.2 — Diseño del simulador de proveedor

## Objetivo

Crear un proveedor ficticio controlable para practicar integraciones de pago sin enviar dinero ni datos reales a terceros.

## Responsabilidad

El Payment Simulator imita el contrato mínimo de un proveedor:

- recibe una solicitud de autorización, captura, void o reembolso;
- aplica el resultado indicado por un escenario de prueba;
- devuelve una respuesta con resultado y referencia ficticia;
- conserva su propio historial de operaciones simuladas e idempotentes.

No calcula saldos de billeteras, no autentica clientes y no decide la autorización de acceso a los pagos de Playment.

## Resultados deterministas

V5 define tres resultados de simulación:

- `APPROVE`: operación permitida por el proveedor simulado;
- `DECLINE`: autorización rechazada por una decisión de negocio;
- `TECHNICAL_FAILURE_BEFORE_PROCESSING`: falla técnica con garantía de que el simulador no produjo el efecto solicitado.

El escenario se configura con tokens de instrumento ficticios o configuración solo de pruebas. Nunca se usan PAN, CVV, credenciales ni instrumentos reales.

La falla después de que el proveedor haya procesado una operación pero antes de que Playment reciba o persista la respuesta queda fuera de esta versión. V7 estudiará ese resultado incierto.

## Contrato de integración

Cada operación lleva:

- una referencia de pago de Playment;
- el tipo de operación;
- importe y moneda cuando correspondan;
- una clave de idempotencia estable para esa operación.

La respuesta indica aprobado, rechazado o falla técnica definida, más una referencia sintética del simulador. No incluye datos sensibles.

El simulador responde de forma síncrona en V5. No publica webhooks ni mensajes; el procesamiento asíncrono se estudiará en V6.

## Límites de confianza

Trata al simulador como un sistema externo aunque se ejecute localmente. Valida sus respuestas y no permitas que cambie identidad del cliente, titularidad o reglas de Playment.

Las acciones de configuración del escenario y control del comercio se aíslan del API público y solo existen en el entorno de pruebas/desarrollo. No deben habilitarse como rutas de producción.

## Casos de prueba

Configura escenarios que produzcan:

- autorización aprobada y posteriormente capturada;
- autorización rechazada;
- falla técnica antes de autorizar;
- captura, void o reembolso válidos;
- operación duplicada con la misma referencia idempotente externa generada por Playment;
- acción incompatible con el estado del pago.

El objetivo es poder repetir cada escenario y obtener un resultado estable y explicable.
