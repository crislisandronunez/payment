# Arquitectura de Playment

**Estado:** arquitectura objetivo para la implementación progresiva de V1–V9  
**Estilo:** monolito modular con arquitectura hexagonal  
**Paquete raíz Java:** `com.cristian.playment`

## 1. Propósito y alcance

Este documento define cómo organizar el código de Playment para que sus reglas financieras sean claras, comprobables y puedan evolucionar a través de las nueve versiones.

Durante V1–V9, Playment se implementa como **un único servicio desplegable y un único proyecto Maven**, organizado como monolito modular. Cada módulo representa una capacidad del negocio y contiene sus propias capas `domain`, `application` e `infrastructure`. Los módulos comparten proceso, pero sus límites se protegen mediante contratos públicos y reglas de dependencias.

La arquitectura acompaña el alcance de cada versión: se incorpora cada adaptador y dependencia cuando una versión lo necesita. Este documento describe la organización objetivo del proyecto; los contratos funcionales siguen definidos por los modelos de negocio y las guías de cada versión. No se crean microservicios de negocio independientes durante V1–V9.

Playment es un laboratorio educativo: no procesa dinero real ni se conecta con instituciones o redes de pago reales.

## 2. Decisiones arquitectónicas

1. **Un servicio y un módulo Maven.** Las capacidades comparten el mismo proceso y se despliegan juntas durante el laboratorio.
2. **Dominio independiente de frameworks.** Las reglas financieras y los objetos de dominio no importan Spring, JPA, Kafka, Redis ni clientes HTTP.
3. **Casos de uso como punto de coordinación.** La aplicación valida el flujo, invoca el dominio y coordina los puertos necesarios sin conocer las tecnologías que los implementan.
4. **Adaptadores reemplazables.** REST, PostgreSQL, Redis, Kafka y los simuladores se conectan mediante puertos; las implementaciones concretas quedan fuera del núcleo.
5. **Módulos por capacidad.** Cada capacidad mantiene su dominio, aplicación e infraestructura. Los detalles internos de un módulo no son dependencias disponibles para los demás.
6. **Comunicación entre módulos por puertos públicos.** Los dominios y las aplicaciones de un módulo no importan paquetes de otros módulos. Solo un adaptador de infraestructura puede invocar el contrato público de otra capacidad; el módulo de destino no conoce al consumidor.
7. **La base de datos es la fuente de verdad financiera desde V2.** No se implementa un repositorio en memoria como sustituto. En V1 se implementan el dominio y los casos de uso mediante puertos y se verifican con pruebas unitarias.
8. **Las transacciones locales protegen invariantes.** Las escrituras financieras relacionadas y el registro outbox se confirman juntos cuando corresponda. No se mantienen transacciones de base de datos abiertas durante llamadas a dependencias externas.
9. **Las fallas distribuidas se resuelven explícitamente.** Idempotencia, outbox/inbox, reintentos, estados pendientes y compensaciones se modelan en sus respectivos casos de uso; no se asume una transacción distribuida.
10. **La configuración y la infraestructura no cambian las reglas del negocio.** Los entornos pueden sustituir adaptadores sin alterar el contrato financiero.

## 3. Módulos, capas y dependencias

Cada módulo de capacidad encapsula su dominio y sus casos de uso. La organización por capacidad evita que Customer, Account, Transfer u otra área se conviertan en paquetes globales compartidos sin propietario claro.

```text
Módulo consumidor
  application ──> puerto de salida propio <── infrastructure adapter
                                                │
                                                └──> contrato público de otra capacidad
```

Dentro de cada módulo, la dirección de dependencias apunta hacia el núcleo:

- Los adaptadores de entrada llaman a los puertos de entrada de su módulo.
- La aplicación depende del dominio de su módulo y de sus propios puertos de salida.
- Los adaptadores de salida implementan los puertos de salida de su módulo.
- El dominio no depende de la aplicación, la infraestructura ni otros módulos.
- El adaptador de infraestructura que integra dos capacidades implementa un puerto de salida del módulo consumidor y llama al contrato público del módulo proveedor.
- La configuración propia de cada módulo conecta sus casos de uso y adaptadores internos. El arranque inicia la aplicación sin implementar lógica de negocio.

Los puertos pertenecen al módulo que los ofrece o los necesita. Los puertos de entrada forman parte del contrato público de una capacidad; los puertos de salida describen lo que esa capacidad necesita. Los contratos entre módulos usan identificadores y tipos explícitos, no entidades internas del dominio, DTO HTTP, entidades ORM ni mensajes Kafka.

### Regla de dependencias entre capacidades

1. `customer.application` y `customer.domain` no importan nada de `account`, `transfer` ni otros módulos.
2. Si `account.application` necesita verificar un cliente, declara su propio puerto de salida, por ejemplo `CustomerLookup`.
3. Un adaptador de `account.infrastructure` implementa ese puerto y consulta el puerto público de lectura expuesto por `customer.application`.
4. El adaptador traduce el resultado al contrato de Account; no expone ni devuelve el agregado interno `Customer`.
5. La misma regla se aplica a cualquier pareja de módulos. No se permiten dependencias inversas ni ciclos.

El punto de arranque no implementa integraciones entre capacidades; esas integraciones pertenecen a los adaptadores de infraestructura del módulo consumidor.

## 4. Estructura de paquetes objetivo

```text
src/main/java/com/cristian/playment/
├── PlaymentApplication.java
├── customer/                 # Cada capacidad usa el patrón domain/application/infrastructure
├── account/
├── transfer/
├── ledger/                   # Movimientos contables e invariantes del ledger
├── payment/
├── reconciliation/
├── notification/
└── bootstrap/
    └── config/

Cada capacidad contiene:
<capacidad>/
├── domain/
├── application/
│   ├── port/in/
│   ├── port/out/
│   └── service/
└── infrastructure/
    ├── in/
    └── out/

src/main/resources/
├── application.yaml
└── db/
    └── migration/

src/test/java/com/cristian/playment/
├── customer/                 # Pruebas paralelas a las capas de cada capacidad
├── account/
├── transfer/
├── ledger/
├── payment/
├── reconciliation/
├── notification/
└── architecture/
```

Se agregan paquetes solo cuando la versión correspondiente introduce esa capacidad. Si una capacidad todavía no existe, no se crea un paquete vacío por anticipado. Las pruebas pueden ajustarse a los paquetes y convenciones efectivamente introducidos.

## 5. Responsabilidad de cada parte

### `domain`

Cada módulo tiene su propio dominio con conceptos y reglas de su capacidad. Transfer modela las transferencias; Ledger modela los movimientos contables y sus invariantes. Los módulos que manejan dinero definen sus propios value objects monetarios (`MoneyAccount`, `MoneyTransfer`, `MoneyLedger`, según corresponda), sin depender de un módulo compartido. Cada value object contiene el importe y la moneda de su capacidad. Los importes usan `BigDecimal` con escala 2; no se utiliza `float` ni `double` para dinero.

- Protege invariantes como saldo no negativo, movimientos equilibrados e importes válidos.
- `MoneyAccount` es el tipo del saldo de Account y reemplaza a `Balance`; `MoneyLedger` registra explícitamente el importe y la moneda de cada movimiento.
- El formato de presentación del dinero pertenece a los adaptadores, no a los value objects del dominio.
- Expresa las transiciones de estado permitidas.
- No importa clases de dominio de otros módulos; las referencias a otra capacidad se expresan mediante identificadores o contratos.
- No contiene controladores, repositorios ORM, consultas SQL, anotaciones de Spring ni llamadas de red.
- No representa una tabla de base de datos: un agregado se diseña para proteger una regla de consistencia del negocio.

### `application`

Cada módulo declara sus casos de uso, comandos/consultas y puertos de entrada y salida.

Los casos de uso coordinan dominio y puertos propios; no importan infraestructura ni implementaciones de otros módulos. Cuando requieren otra capacidad, dependen de un puerto de salida propio, no de sus repositorios ni entidades internas.

### `infrastructure`

Cada módulo contiene los adaptadores de entrada y salida que traducen contratos externos a sus puertos. Los adaptadores de integración entre capacidades viven en infraestructura del módulo consumidor y son el único código de negocio que importa contratos públicos de otra capacidad.

Los adaptadores de persistencia, mensajería, caché y simuladores traducen a las tecnologías concretas. En V1–V9, los simuladores son adaptadores del mismo Playment: emulan contratos y fallos de proveedor, pero no constituyen microservicios de negocio independientes ni se conectan a redes de pago reales.

### `bootstrap`

Contiene el punto de entrada y configuración global del servicio. El cableado interno de cada capacidad se mantiene en su propia infraestructura. El arranque no importa paquetes de capacidades para integrar módulos ni contiene reglas financieras.

## 6. Organización por capacidad

Todas las capacidades siguen el mismo patrón vertical:

```text
<capacidad>/
├── domain/
├── application/
│   ├── port/in/
│   ├── port/out/
│   └── service/
└── infrastructure/
    ├── in/
    └── out/
```

Las capacidades previstas son `customer`, `account`, `transfer`, `ledger`, `payment`, `reconciliation` y `notification`. Transfer y Ledger son módulos independientes; sus interacciones siguen la regla de puertos y adaptadores entre capacidades. Los adaptadores concretos se agregan en la capacidad que los utiliza; no se crean paquetes vacíos para capacidades aún no introducidas.

## 7. Flujos arquitectónicos importantes

### Transferencia interna (flujo persistido desde V2)

1. El adaptador REST autentica la solicitud, valida su forma y llama al puerto de entrada. El contrato y el caso de uso se definen en V1; la ejecución end-to-end con estado durable espera a que V2 incorpore persistencia.
2. El caso de uso de Transfer obtiene las cuentas mediante los puertos públicos necesarios y aplica las reglas de propiedad y elegibilidad. Las llamadas a Account se realizan mediante un puerto de salida de Transfer y un adaptador de integración.
3. El dominio valida importe, fondos y las invariantes de la transferencia.
4. Transfer coordina el registro de la operación con Ledger mediante sus puertos de salida y los adaptadores de integración correspondientes. La transferencia y sus dos movimientos contables se guardan en una única transacción local atómica.
5. Se devuelve el resultado del caso de uso y el adaptador REST lo convierte a respuesta HTTP.

Un rechazo no debe dejar movimientos parciales. La persistencia debe hacer cumplir las invariantes también bajo concurrencia, no solo confiar en una lectura previa del saldo.

### Comando idempotente de pago

La aplicación reserva la clave y la operación antes de invocar el simulador, conforme a V5. La reserva se confirma en una transacción local corta. La llamada externa ocurre fuera de esa transacción; luego otra transacción local registra el resultado. Una operación en curso no inicia una segunda operación externa para el mismo pago. Los resultados inciertos se resuelven según los contratos de V5 y V7, no mediante reintentos ciegos.

### Evento financiero

Cuando un cambio financiero requiere notificación, el cambio de negocio y el registro outbox se guardan atómicamente. Un publicador independiente entrega el evento a Kafka. Los consumidores deduplican con inbox y confirman el offset de acuerdo con el resultado persistido. La entrega puede repetirse; los efectos de negocio no deben duplicarse.

### Lectura con caché

La aplicación consulta mediante un puerto. El adaptador de caché puede responder desde Redis o recurrir a PostgreSQL según la política definida. Una falla o pérdida de caché no altera los saldos; los datos se reconstruyen desde la fuente persistente. El comportamiento de fallback y su medición siguen V8.

### Integración entre capacidades

Las interacciones entre capacidades atraviesan un puerto del módulo consumidor y un adaptador de integración de su infraestructura. Dentro del monolito, el adaptador invoca el contrato público del módulo proveedor localmente; no convierte la interacción en una llamada de red ni aplica patrones de resiliencia distribuida a una llamada en proceso.

Las llamadas a PostgreSQL, Kafka, Redis y al proveedor simulado sí atraviesan adaptadores de salida. Los timeouts, reintentos, circuit breaker y bulkhead de V7 se aplican al límite del proveedor simulado, donde se ensayan respuestas controladas, demoras, fallas y resultados inciertos.

## 8. Evolución de la arquitectura por versión

| Versión | Incorporación arquitectónica |
|---|---|
| V1 | Módulos de Customer, Account, Transfer y Ledger con dominio, aplicación y puertos; contrato HTTP y pruebas unitarias de dominio y aplicación. No se usa un repositorio en memoria como almacenamiento de aplicación. |
| V2 | Adaptadores relacionales, migraciones y límites transaccionales; conectan los puertos y habilitan la ejecución end-to-end con persistencia durable. |
| V3 | Autenticación, autorización, secretos y auditoría en los límites apropiados, sin trasladar reglas financieras al controlador. |
| V4 | Puertos y persistencia para idempotencia; protección frente a concurrencia y solicitudes repetidas. |
| V5 | Módulo Payment, puerto del proveedor y simulador controlado dentro del servicio; reserva y finalización idempotente en transacciones separadas de la llamada al simulador. |
| V6 | Eventos versionados, outbox/inbox, productor, consumidores, reintentos y DLQ. |
| V7 | Estados distribuidos, compensaciones, resiliencia ante simuladores y conciliación/liquidación. |
| V8 | Medición de rendimiento, consultas e índices, caché opcional y procesamiento acotado en memoria. |
| V9 | Métricas, logs, trazas, salud, apagado ordenado, despliegue y recuperación de persistencia y mensajería. |

Las versiones agregan capacidades sobre la misma aplicación desplegable. No implican desplegar nueve servicios ni reescribir las reglas de versiones anteriores.

## 9. Evolución posterior a V9: extracción a microservicios

Una vez completadas V1–V9, los límites modulares sirven como base para estudiar la extracción gradual de capacidades a servicios independientes. Los adaptadores de integración locales pueden sustituirse por adaptadores de transporte, como REST, mensajería o gRPC, y la plataforma puede incorporar Spring Cloud Gateway, Config Server, descubrimiento y despliegue con Docker/Kubernetes según los objetivos de esa etapa.

La extracción no es necesariamente un reemplazo mecánico de configuración o adaptadores. Cada servicio necesita propiedad clara de sus datos, contratos remotos versionados y decisiones explícitas sobre consistencia, transacciones distribuidas, reintentos y fallas de red. Es una ampliación de aprendizaje posterior a V9, no cambia el alcance de las nueve versiones.

## 10. Transacciones, consistencia y errores

- Una transacción ACID local protege los cambios que deben confirmarse juntos dentro de PostgreSQL.
- Las restricciones de base de datos complementan las validaciones del dominio y protegen frente a carreras y escrituras concurrentes.
- No se mantiene una transacción SQL abierta durante una llamada a Kafka, Redis o un simulador.
- No se promete atomicidad entre PostgreSQL y un sistema externo. Outbox, inbox, idempotencia, estados pendientes y compensaciones resuelven esos límites.
- Los errores de negocio se distinguen de fallas técnicas y se traducen en los adaptadores de entrada a las respuestas documentadas.
- Ante una falla, no se devuelve una respuesta exitosa ficticia ni se oculta el resultado incierto de una operación externa.
- Los saldos se derivan o verifican contra el ledger persistido conforme a las guías; una caché no es evidencia contable.

El mecanismo concreto para aplicar límites transaccionales debe preservar la independencia del dominio. Si el framework requiere configuración o interceptores, estos se mantienen fuera del dominio y se documentan junto al adaptador de persistencia.

## 11. Estrategia de pruebas

- **Dominio:** pruebas unitarias rápidas para reglas, invariantes, límites monetarios y transiciones, sin Spring ni infraestructura.
- **Aplicación:** pruebas unitarias de los casos de uso para validar coordinación, fallos y resultados.
- **Adaptadores:** pruebas de integración para HTTP, PostgreSQL, Kafka, Redis o simuladores cuando se incorporen.
- **Arquitectura:** verificaciones que impidan dependencias desde `domain` hacia frameworks/adaptadores, importaciones cruzadas desde `domain`/`application` y dependencias cíclicas entre capacidades. Solo los adaptadores de infraestructura pueden importar contratos públicos de otros módulos.
- **Concurrencia y recuperación:** pruebas explícitas para idempotencia, atomicidad, reintentos, resultados inciertos y restauración según los hitos de V4–V9.

Las pruebas de dominio no deben requerir levantar toda la aplicación. Las pruebas de integración sí deben usar infraestructura reproducible y comprobar los contratos reales del adaptador.

## 12. Convenciones para mantener la arquitectura

1. Antes de agregar una clase, identificar si representa una regla del dominio, un caso de uso, un puerto o una traducción de infraestructura.
2. No importar Spring, JPA, Kafka, Redis ni paquetes de otra capacidad desde `domain` o `application`.
3. Las integraciones entre capacidades se realizan exclusivamente mediante un puerto del consumidor y un adaptador de su `infrastructure` que utiliza el contrato público del proveedor.
4. No permitir que controladores o consumidores implementen reglas financieras.
5. No retornar entidades ORM, DTO HTTP ni agregados internos de otra capacidad a través de los contratos entre módulos.
6. El arranque se limita a iniciar la aplicación; no importa capacidades para integrarlas ni accede a detalles internos.
7. Mantener el código y los nombres bajo el paquete raíz `com.cristian.playment`.
8. Actualizar este documento si cambia una decisión arquitectónica; actualizar los modelos de negocio solo si cambia el comportamiento prometido.

## 13. Relación con la documentación de versiones

Este documento describe la organización y las decisiones técnicas transversales. Los contratos financieros y el alcance funcional siguen definidos por los [modelos de negocio](docs/modelo%20de%20negocio/); las decisiones específicas de implementación y sus criterios de validación se detallan en las [guías](docs/guias/). Si hubiera una discrepancia, no se debe inferir una regla financiera nueva desde esta arquitectura: se debe resolver contra el modelo de negocio y la guía de la versión correspondiente.
