# Arquitectura de Playment

**Estado:** arquitectura objetivo para la implementación progresiva de V1–V9  
**Estilo:** monolito modular con arquitectura hexagonal  
**Paquete raíz Java:** `com.cristian.playment`

## 1. Propósito y alcance

Este documento define cómo organizar el código de Playment para que sus reglas financieras sean claras, comprobables y puedan evolucionar a través de las nueve versiones.

Playment se implementa como **un único servicio desplegable y un único módulo Maven**. La arquitectura hexagonal separa el dominio y los casos de uso de los detalles de entrada, persistencia, mensajería y proveedores simulados. No se crean microservicios separados para cada capacidad ni para los simuladores.

La arquitectura acompaña el alcance de cada versión: se incorpora cada adaptador y dependencia cuando una versión lo necesita. El árbol de paquetes de este documento es una referencia de destino, no una indicación de crear desde el principio paquetes vacíos para todas las versiones.

Playment es un laboratorio educativo: no procesa dinero real ni se conecta con instituciones o redes de pago reales.

## 2. Decisiones arquitectónicas

1. **Un servicio y un módulo Maven.** Las capacidades comparten el mismo proceso y se despliegan juntas durante el laboratorio.
2. **Dominio independiente de frameworks.** Las reglas financieras y los objetos de dominio no importan Spring, JPA, Kafka, Redis ni clientes HTTP.
3. **Casos de uso como punto de coordinación.** La aplicación valida el flujo, invoca el dominio y coordina los puertos necesarios sin conocer las tecnologías que los implementan.
4. **Adaptadores reemplazables.** REST, PostgreSQL, Redis, Kafka y los simuladores se conectan mediante puertos; las implementaciones concretas quedan fuera del núcleo.
5. **La base de datos es la fuente de verdad financiera.** La caché acelera lecturas, pero nunca determina saldos ni reemplaza el ledger.
6. **Las transacciones locales protegen invariantes.** Las escrituras financieras relacionadas y el registro outbox se confirman juntos cuando corresponda. No se mantienen transacciones de base de datos abiertas durante llamadas de red a simuladores.
7. **Las fallas distribuidas se resuelven explícitamente.** Idempotencia, outbox/inbox, reintentos, estados pendientes y compensaciones se modelan en sus respectivos casos de uso; no se asume una transacción distribuida.
8. **La configuración y la infraestructura no cambian las reglas del negocio.** Los entornos pueden sustituir adaptadores sin alterar el contrato financiero.

## 3. Capas y dirección de dependencias

```text
Adaptadores de entrada
        |
        v
Puertos de entrada / Casos de uso
        |
        +------> Dominio
        |
        v
Puertos de salida
        ^
        |
Adaptadores de salida
```

La dirección de dependencias del código apunta hacia el núcleo:

- Los adaptadores de entrada llaman a puertos de entrada.
- Los casos de uso dependen de conceptos del dominio y de puertos de salida.
- Los adaptadores de salida implementan puertos de salida.
- El dominio no depende de la aplicación ni de los adaptadores.
- La configuración inicia y conecta las implementaciones concretas.

Los puertos son interfaces propiedad del núcleo que expresan lo que este necesita o expone. No deben copiar tipos de framework ni modelos de transporte. Los DTO HTTP, entidades ORM y mensajes Kafka se convierten a tipos propios del núcleo en el límite del adaptador.

## 4. Estructura de paquetes objetivo

```text
src/main/java/com/cristian/playment/
├── PlaymentApplication.java
├── domain/
│   ├── account/
│   ├── customer/
│   ├── transfer/
│   ├── ledger/
│   ├── payment/
│   ├── reconciliation/
│   └── notification/
├── application/
│   ├── port/
│   │   ├── in/
│   │   └── out/
│   └── service/
├── adapter/
│   ├── in/
│   │   ├── web/
│   │   └── messaging/
│   │       └── kafka/
│   └── out/
│       ├── persistence/
│       │   └── postgres/
│       ├── cache/
│       │   └── redis/
│       ├── messaging/
│       │   └── kafka/
│       ├── payment/
│       │   └── simulator/
│       └── settlement/
│           └── simulator/
└── config/

src/main/resources/
├── application.yaml
└── db/
    └── migration/

src/test/java/com/cristian/playment/
├── domain/
├── application/
├── adapter/
└── architecture/
```

Se agregan paquetes solo cuando la versión correspondiente introduce esa capacidad. Si una capacidad todavía no existe, no se crea un paquete vacío por anticipado. Las pruebas pueden ajustarse a los paquetes y convenciones efectivamente introducidos.

## 5. Responsabilidad de cada parte

### `domain`

Contiene las reglas financieras y conceptos del negocio: importes, cuentas, transferencias, movimientos contables, pagos, reembolsos, conciliación y estados válidos.

- Protege invariantes como saldo no negativo, movimientos equilibrados e importes válidos.
- Expresa las transiciones de estado permitidas.
- No contiene controladores, repositorios ORM, consultas SQL, anotaciones de Spring ni llamadas de red.
- No representa una tabla de base de datos: un agregado se diseña para proteger una regla de consistencia del negocio.

### `application.port.in`

Declara las operaciones que el sistema ofrece a sus adaptadores de entrada, por ejemplo `TransferFunds`, `GetAccountBalance`, `CapturePayment` o `ReconcileSettlement`.

Los puertos reciben comandos o consultas con tipos de aplicación, no objetos `HttpRequest`, entidades JPA ni mensajes Kafka.

### `application.service`

Implementa los casos de uso. Coordina validaciones de flujo, carga y persistencia de agregados, invocación del dominio, autorización contextual cuando corresponda y publicación mediante puertos.

La aplicación no debe duplicar reglas que pertenecen al dominio ni exponer detalles de infraestructura. Las operaciones de lectura y escritura pueden tener caminos diferentes si eso simplifica el caso de uso sin debilitar las invariantes.

### `application.port.out`

Declara las capacidades externas que necesita la aplicación, por ejemplo:

- Cargar y guardar cuentas, transferencias, ledger y pagos.
- Reservar y completar claves idempotentes.
- Solicitar operaciones a un proveedor de pago o liquidación simulado.
- Guardar y publicar eventos, administrar inbox/outbox y registrar intentos.
- Consultar o actualizar lecturas en caché cuando esa optimización exista.
- Obtener tiempo, identificadores u otros recursos que deban controlarse en pruebas.

Los puertos deben reflejar necesidades del caso de uso, no ser una capa genérica que replique todas las operaciones de una tecnología.

### `adapter.in`

Traduce entradas externas al modelo de aplicación y convierte resultados o errores a contratos de transporte.

- `web`: endpoints REST, autenticación/autorización técnica, validación de formato, DTO HTTP y mapeo de errores.
- `messaging.kafka`: consumidores que convierten mensajes en comandos de aplicación y aplican las reglas de confirmación y offset establecidas para V6–V9.

Un controlador no contiene reglas de saldo, transiciones de pago ni lógica de persistencia.

### `adapter.out`

Implementa los puertos de salida y traduce entre los tipos del núcleo y la tecnología concreta.

- `persistence.postgres`: repositorios SQL/ORM, mapeadores, migraciones y restricciones de integridad.
- `cache.redis`: caché descartable con expiración e invalidación definidas; ante fallo debe seguirse la política de degradación de V8/V9.
- `messaging.kafka`: publicación y consumo, outbox/inbox, reintentos y DLQ según los contratos de V6.
- `payment.simulator` y `settlement.simulator`: proveedores falsos controlables para practicar latencia, errores, timeout y resultados inciertos.

Los simuladores son adaptadores del mismo Playment. No son servicios de negocio independientes ni deben introducir conexiones con proveedores reales.

### `config`

Contiene el cableado de dependencias, configuración de Spring y opciones por entorno. No contiene reglas financieras. Las credenciales y secretos se suministran por configuración segura y no se versionan.

## 6. Organización por capacidad

El árbol puede agruparse por capas —como en el ejemplo— mientras el proyecto es pequeño. Dentro de cada capa se agrupan los tipos por capacidad (`transfer`, `payment`, etc.) para evitar paquetes globales con clases sin relación.

Al crecer, cada capacidad puede hacerse más visible en todas las capas sin convertirse automáticamente en un módulo o servicio separado. La separación física solo se reconsiderará si existe una necesidad demostrable y no como requisito para aplicar arquitectura hexagonal.

## 7. Flujos arquitectónicos importantes

### Transferencia interna

1. El adaptador REST autentica la solicitud, valida su forma y llama al puerto de entrada.
2. El caso de uso obtiene las cuentas mediante puertos y aplica las reglas de propiedad y elegibilidad.
3. El dominio valida importe, fondos y las invariantes de la transferencia.
4. El adaptador de persistencia guarda la transferencia y sus movimientos en una transacción local atómica.
5. Se devuelve el resultado del caso de uso y el adaptador REST lo convierte a respuesta HTTP.

Un rechazo no debe dejar movimientos parciales. La persistencia debe hacer cumplir las invariantes también bajo concurrencia, no solo confiar en una lectura previa del saldo.

### Comando idempotente de pago

La aplicación reserva la clave y la operación antes de invocar el simulador, conforme a V5. La reserva se confirma en una transacción local corta. La llamada externa ocurre fuera de esa transacción; luego otra transacción local registra el resultado. Una operación en curso no inicia una segunda operación externa para el mismo pago. Los resultados inciertos se resuelven según los contratos de V5 y V7, no mediante reintentos ciegos.

### Evento financiero

Cuando un cambio financiero requiere notificación, el cambio de negocio y el registro outbox se guardan atómicamente. Un publicador independiente entrega el evento a Kafka. Los consumidores deduplican con inbox y confirman el offset de acuerdo con el resultado persistido. La entrega puede repetirse; los efectos de negocio no deben duplicarse.

### Lectura con caché

La aplicación consulta mediante un puerto. El adaptador de caché puede responder desde Redis o recurrir a PostgreSQL según la política definida. Una falla o pérdida de caché no altera los saldos; los datos se reconstruyen desde la fuente persistente. El comportamiento de fallback y su medición siguen V8.

## 8. Evolución de la arquitectura por versión

| Versión | Incorporación arquitectónica |
|---|---|
| V1 | Dominio de cuentas, transferencias y ledger; casos de uso y adaptador HTTP. |
| V2 | Adaptador relacional, migraciones y límites transaccionales para persistencia financiera. |
| V3 | Autenticación, autorización, secretos y auditoría en los límites apropiados, sin trasladar reglas financieras al controlador. |
| V4 | Puertos y persistencia para idempotencia; protección frente a concurrencia y solicitudes repetidas. |
| V5 | Dominio de pagos, puerto del proveedor y simulador; reserva y finalización idempotente en transacciones separadas de la llamada externa. |
| V6 | Eventos versionados, outbox/inbox, productor, consumidores, reintentos y DLQ. |
| V7 | Estados distribuidos, compensaciones, resiliencia ante simuladores y conciliación/liquidación. |
| V8 | Medición de rendimiento, consultas e índices, caché opcional y procesamiento acotado en memoria. |
| V9 | Métricas, logs, trazas, salud, apagado ordenado, despliegue y recuperación de persistencia y mensajería. |

Las versiones agregan implementaciones y capacidades sobre la misma aplicación. No implican desplegar nueve servicios ni reescribir las reglas de versiones anteriores.

## 9. Transacciones, consistencia y errores

- Una transacción ACID local protege los cambios que deben confirmarse juntos dentro de PostgreSQL.
- Las restricciones de base de datos complementan las validaciones del dominio y protegen frente a carreras y escrituras concurrentes.
- No se mantiene una transacción SQL abierta durante una llamada a Kafka, Redis o un simulador.
- No se promete atomicidad entre PostgreSQL y un sistema externo. Outbox, inbox, idempotencia, estados pendientes y compensaciones resuelven esos límites.
- Los errores de negocio se distinguen de fallas técnicas y se traducen en los adaptadores de entrada a las respuestas documentadas.
- Ante una falla, no se devuelve una respuesta exitosa ficticia ni se oculta el resultado incierto de una operación externa.
- Los saldos se derivan o verifican contra el ledger persistido conforme a las guías; una caché no es evidencia contable.

El mecanismo concreto para aplicar límites transaccionales debe preservar la independencia del dominio. Si el framework requiere configuración o interceptores, estos se mantienen fuera del dominio y se documentan junto al adaptador de persistencia.

## 10. Estrategia de pruebas

- **Dominio:** pruebas unitarias rápidas para reglas, invariantes, límites monetarios y transiciones, sin Spring ni infraestructura.
- **Aplicación:** pruebas de casos de uso con dobles de los puertos para validar coordinación, fallos y resultados.
- **Adaptadores:** pruebas de integración para HTTP, PostgreSQL, Kafka, Redis o simuladores cuando se incorporen.
- **Arquitectura:** verificaciones que impidan dependencias desde `domain` hacia frameworks/adaptadores y dependencias entre adaptadores que eviten los puertos.
- **Concurrencia y recuperación:** pruebas explícitas para idempotencia, atomicidad, reintentos, resultados inciertos y restauración según los hitos de V4–V9.

Las pruebas de dominio no deben requerir levantar toda la aplicación. Las pruebas de integración sí deben usar infraestructura reproducible y comprobar los contratos reales del adaptador.

## 11. Convenciones para mantener la arquitectura

1. Antes de agregar una clase, identificar si representa una regla del dominio, un caso de uso, un puerto o una traducción de infraestructura.
2. No importar Spring, JPA, Kafka o Redis desde `domain`.
3. No permitir que controladores o consumidores implementen reglas financieras.
4. No retornar entidades ORM ni DTO HTTP desde los puertos del núcleo.
5. Mantener el código y los nombres en el paquete raíz existente `com.cristian.playment`.
6. No crear servicios, módulos Maven ni infraestructura que la versión actual todavía no necesita.
7. Actualizar este documento si una decisión arquitectónica cambia; actualizar los modelos de negocio solo si cambia el comportamiento prometido.

## 12. Relación con la documentación de versiones

Este documento describe la organización y las decisiones técnicas transversales. Los contratos financieros y el alcance funcional siguen definidos por los [modelos de negocio](docs/modelo%20de%20negocio/); las decisiones específicas de implementación y sus criterios de validación se detallan en las [guías](docs/guias/). Si hubiera una discrepancia, no se debe inferir una regla financiera nueva desde esta arquitectura: se debe resolver contra el modelo de negocio y la guía de la versión correspondiente.
