# Playment — laboratorio de ingeniería financiera

Playment es un proyecto educativo para estudiar, practicar y conservar como material de consulta los conceptos centrales del desarrollo de software financiero. El caso de negocio será una billetera simulada que evoluciona gradualmente: empieza con transferencias internas y, versión a versión, incorpora persistencia, seguridad, concurrencia, pagos simulados, mensajería, resiliencia y operación.

No procesa dinero real ni se conecta con bancos, redes de pago o tarjetas reales. Su propósito es permitir que cada concepto técnico se practique sobre un mismo dominio, con reglas financieras explícitas y ejercicios progresivos.

## Enfoque del proyecto

La documentación se completa y revisa antes de comenzar el desarrollo. Cada versión define un alcance de negocio y se acompaña con material de estudio y ejercicios. El código futuro implementará ese alcance; no será la fuente implícita de las reglas.

Las versiones aceptadas conservan su alcance e identidad. Se pueden aclarar y perfeccionar sus documentos sin crear otra versión siempre que no cambie lo que esa versión promete; una ampliación del alcance sí requiere una nueva versión. La seguridad, las pruebas y la observabilidad se consideran desde las primeras versiones y se profundizan a medida que el sistema crece.

## Documentación

- [Arquitectura de Playment](ARQUITECTURA.md): organización hexagonal del servicio y evolución de V1–V9.
- `docs/modelo de negocio/`: alcance, actores, entidades, flujos, reglas, invariantes y resultados que cada versión debe garantizar, sin atar el contrato a una tecnología.
- `docs/guias/`: conceptos técnicos y decisiones de implementación que permiten cumplir los contratos del modelo.
- `docs/ejercicios/`: ejercicios asociados a las reglas y guías, con objetivos y criterios de validación.

La documentación de V1 está finalizada:

- [Modelo de negocio V1 — Transferencias internas](docs/modelo%20de%20negocio/v1-transferencias-internas.md)
- Guías V1:
  - [Modelado de dominio e invariantes](docs/guias/v1/01-modelado-de-dominio-e-invariantes.md)
  - [Dinero y registro contable](docs/guias/v1/02-dinero-y-registro-contable.md)
  - [API, validación y errores](docs/guias/v1/03-api-validacion-y-errores.md)
  - [Pruebas de reglas e invariantes](docs/guias/v1/04-pruebas-de-reglas-e-invariantes.md)
- [Ejercicios V1](docs/ejercicios/v1/ejercicios-v1.md)

Las guías se encuentran en `docs/guias/v1/`. La implementación no comienza hasta completar y revisar la documentación de todas las versiones.

La documentación de V2 también está finalizada:

- [Modelo de negocio V2 — Persistencia confiable](docs/modelo%20de%20negocio/v2-persistencia-confiable.md)
- Guías V2:
  - [Modelo relacional y esquema](docs/guias/v2/01-modelo-relacional-y-esquema.md)
  - [Transacciones y ACID](docs/guias/v2/02-transacciones-y-acid.md)
  - [Integridad, migraciones e índices](docs/guias/v2/03-integridad-migraciones-e-indices.md)
  - [Conexiones y pruebas de integración](docs/guias/v2/04-conexiones-y-pruebas-de-integracion.md)
- [Ejercicios V2](docs/ejercicios/v2/ejercicios-v2.md)

La documentación de V3 también está finalizada:

- [Modelo de negocio V3 — Seguridad y control de acceso](docs/modelo%20de%20negocio/v3-seguridad-y-control-de-acceso.md)
- Guías V3:
  - [Autenticación, credenciales y sesiones](docs/guias/v3/01-autenticacion-credenciales-y-sesiones.md)
  - [Autorización y seguridad de API](docs/guias/v3/02-autorizacion-y-seguridad-de-api.md)
  - [Protección de datos, secretos y auditoría](docs/guias/v3/03-datos-secretos-y-auditoria.md)
  - [Modelado de amenazas y pruebas de seguridad](docs/guias/v3/04-amenazas-y-pruebas-de-seguridad.md)
- [Ejercicios V3](docs/ejercicios/v3/ejercicios-v3.md)

La documentación de V4 también está finalizada:

- [Modelo de negocio V4 — Idempotencia y concurrencia](docs/modelo%20de%20negocio/v4-idempotencia-y-concurrencia.md)
- Guías V4:
  - [Idempotencia y claves de solicitud](docs/guias/v4/01-idempotencia-y-claves.md)
  - [Concurrencia y paralelismo](docs/guias/v4/02-concurrencia-y-paralelismo.md)
  - [Bloqueos y aislamiento en PostgreSQL](docs/guias/v4/03-bloqueos-y-aislamiento.md)
  - [Pruebas de idempotencia y concurrencia](docs/guias/v4/04-pruebas-de-concurrencia.md)
- [Ejercicios V4](docs/ejercicios/v4/ejercicios-v4.md)

La documentación de V5 también está finalizada:

- [Modelo de negocio V5 — Pagos y simulador de proveedor](docs/modelo%20de%20negocio/v5-pagos-y-simulador-de-proveedor.md)
- Guías V5:
  - [Ciclo de vida de un pago](docs/guias/v5/01-ciclo-de-vida-de-pago.md)
  - [Diseño del simulador de proveedor](docs/guias/v5/02-simulador-de-proveedor.md)
  - [Idempotencia y operaciones de pago](docs/guias/v5/03-idempotencia-y-operaciones-de-pago.md)
  - [Seguridad y datos de pago](docs/guias/v5/04-seguridad-y-datos-de-pago.md)
- [Ejercicios V5](docs/ejercicios/v5/ejercicios-v5.md)

La documentación de V6 también está finalizada:

- [Modelo de negocio V6 — Eventos y mensajería](docs/modelo%20de%20negocio/v6-eventos-y-mensajeria.md)
- Guías V6:
  - [Eventos y contratos](docs/guias/v6/01-eventos-y-contratos.md)
  - [Kafka, tópicos y consumidores](docs/guias/v6/02-kafka-topicos-y-consumidores.md)
  - [Outbox, inbox y entrega al menos una vez](docs/guias/v6/03-outbox-inbox-y-entrega.md)
  - [Reintentos, orden y mensajes fallidos](docs/guias/v6/04-reintentos-orden-y-dlq.md)
- [Ejercicios V6](docs/ejercicios/v6/ejercicios-v6.md)

La documentación de V7 también está finalizada:

- [Modelo de negocio V7 — Sistemas distribuidos, resiliencia y conciliación](docs/modelo%20de%20negocio/v7-distribucion-resiliencia-y-conciliacion.md)
- Guías V7:
  - [Consistencia y límites distribuidos](docs/guias/v7/01-consistencia-y-limites-distribuidos.md)
  - [Sagas y compensaciones](docs/guias/v7/02-sagas-y-compensaciones.md)
  - [Resiliencia ante fallos del proveedor](docs/guias/v7/03-resiliencia-y-fallos.md)
  - [Conciliación y liquidación simulada](docs/guias/v7/04-conciliacion-y-liquidacion.md)
- [Ejercicios V7](docs/ejercicios/v7/ejercicios-v7.md)

La documentación de V8 también está finalizada:

- [Modelo de negocio V8 — Rendimiento, caché y cuellos de botella](docs/modelo%20de%20negocio/v8-rendimiento-cache-y-cuello-de-botella.md)
- Guías V8:
  - [Medición y pruebas de carga](docs/guias/v8/01-medicion-y-pruebas-de-carga.md)
  - [Consultas, índices y cuellos de botella de base de datos](docs/guias/v8/02-consultas-indices-y-cuello-de-base-de-datos.md)
  - [Caché y consistencia de lecturas](docs/guias/v8/03-cache-y-consistencia-de-lecturas.md)
  - [Memoria, JVM y procesamiento acotado](docs/guias/v8/04-memoria-jvm-y-procesamiento.md)
- [Ejercicios V8](docs/ejercicios/v8/ejercicios-v8.md)

La documentación de V9 también está finalizada:

- [Modelo de negocio V9 — Operación, observabilidad y recuperación](docs/modelo%20de%20negocio/v9-operacion-observabilidad-y-recuperacion.md)
- Guías V9:
  - [Observabilidad, SLIs y alertas](docs/guias/v9/01-observabilidad-slis-y-alertas.md)
  - [Despliegue, configuración y apagado seguro](docs/guias/v9/02-despliegue-configuracion-y-apagado.md)
  - [Backups, restauración y recuperación](docs/guias/v9/03-backups-restauracion-y-recuperacion.md)
  - [Incidentes y runbooks](docs/guias/v9/04-incidentes-y-runbooks.md)
- [Ejercicios V9](docs/ejercicios/v9/ejercicios-v9.md)

Los modelos fijan el comportamiento esperado; las guías fijan cómo se implementan y verifican las decisiones técnicas. Los ejercicios practican esos contratos ya definidos: no dejan decisiones esenciales pendientes para el inicio del desarrollo.

## Hoja de ruta documental

| Versión | Evolución principal |
|---|---|
| V1 | Cuentas y transferencias internas |
| V2 | Persistencia y transacciones de base de datos |
| V3 | Seguridad y control de acceso |
| V4 | Idempotencia, concurrencia y paralelismo |
| V5 | Ciclo de vida de pagos y simulador de proveedor |
| V6 | Eventos y mensajería |
| V7 | Sistemas distribuidos, consistencia, resiliencia y conciliación |
| V8 | Rendimiento, caché y análisis de cuellos de botella |
| V9 | Observabilidad, operación y recuperación |

Esta hoja de ruta organiza el crecimiento previsto del proyecto. Cada versión se documentará antes de iniciar su implementación.
