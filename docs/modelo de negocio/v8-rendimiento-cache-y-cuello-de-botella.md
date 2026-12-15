# Modelo de negocio — V8: Rendimiento, caché y cuellos de botella

**Versión:** 8.0  
**Base:** Modelo de negocio V7 — Sistemas distribuidos, resiliencia y conciliación

## 1. Propósito

Definir un perfil de carga medible para Playment y reducir la latencia de consultas frecuentes sin debilitar la corrección financiera. V8 incorpora caché de lectura, análisis de consultas, pruebas de carga y medición de memoria.

Las reglas de transferencias y pagos no cambian. El ledger persistido sigue siendo la fuente de verdad y la caché nunca decide si una operación monetaria puede ejecutarse.

## 2. Alcance

V8 añade:

- Una caché compartida de resúmenes de saldo para consultas de solo lectura.
- Invalidación de esos resúmenes tras transferencias confirmadas, mediante eventos V6.
- Caída segura a la fuente persistente si la caché no está disponible.
- Pruebas reproducibles de rendimiento con tamaño de datos y carga definidos.
- Análisis de latencia, throughput, errores, CPU, memoria, consultas y conexiones.
- Procesamiento paginado o en streaming para conjuntos grandes, sin cargar reportes completos en memoria.

## 3. Reglas de caché

1. El ledger persistido sigue siendo la fuente de verdad de cada saldo.
2. Solo se puede usar caché para consultar un resumen de saldo; nunca para validar fondos de una transferencia, autorizar un pago o calcular una liquidación.
3. La consulta de saldo puede devolver una vista temporalmente desactualizada durante un máximo de 2 segundos desde el instante del snapshot de datos indicado por `asOf`.
4. Una entrada cuyo valor ya tenga 2 segundos de antigüedad no se sirve, aunque su escritura o una invalidación retrasada haya ocurrido después.
5. Una transferencia confirmada genera la invalidación de las cachés de las cuentas afectadas. La entrega de esa invalidación es asíncrona mediante eventos V6.
6. La expiración limita la antigüedad incluso si la caché o el servicio de mensajería están temporalmente indisponibles.
7. El servicio autoriza al cliente antes de consultar la caché; nunca usa la presencia de una clave como permiso de acceso.
8. Si la caché falla, la lectura se resuelve desde la fuente persistente. Si también falla la fuente de verdad, la consulta falla explícitamente; no se devuelve un valor vencido indefinidamente.
9. La caché tiene memoria y cantidad de entradas acotadas. Una expulsión solo produce un miss y una nueva lectura de la fuente persistente.

Las capturas y reembolsos de V5 no modifican el saldo de billetera y no invalidan esta caché.

## 4. Requisitos de rendimiento

El perfil reproducible, sus umbrales de latencia y la definición de la tasa de aciertos de caché se fijan en la guía V8.1. Son objetivos de comparación en el entorno educativo, no SLO de producción. Ninguna optimización puede causar saldo negativo, movimiento desparejado, doble efecto ni violación de idempotencia.

## 5. Reglas de diagnóstico

- Medir un baseline antes de optimizar.
- Informar p50, p95, p99, throughput, errores y recursos; el promedio por sí solo no representa las colas de latencia.
- Identificar la capa que consume el tiempo: API, caché, consulta SQL, pool de conexiones, broker o proveedor simulado.
- Cambiar una variable por vez y comparar con la misma carga y conjunto de datos.
- Mantener las invariantes financieras y las pruebas de V1–V7 en toda optimización.

## 6. Fuera de alcance

V8 no incluye:

- Uso de caché como fuente autoritativa de saldo o estado de pago.
- Caché de credenciales, sesiones o datos de tarjeta.
- Particionado de bases, read replicas, multi-región o escalado automático.
- Cambios del modelo contable para mantener un saldo materializado autoritativo.
- Alertas, SLO operativos, dashboards de producción, backups y recuperación; se documentan en V9.

## 7. Criterios de aceptación de V8

V8 cumple su modelo cuando:

- La caché reduce la latencia de lecturas en el perfil definido sin intervenir en decisiones financieras.
- Una transferencia siempre valida el saldo actualizado desde el ledger persistido bajo las reglas de concurrencia de V4.
- Una invalidación eventual o un miss no permite servir un saldo con más de 2 segundos de antigüedad medidos desde `asOf`.
- La caché indisponible no produce falsos éxitos ni pierde acceso a la fuente persistente.
- Las mediciones cumplen los objetivos del perfil o documentan con evidencia el cuello de botella que impide cumplirlos.
- Los movimientos y saldos siguen siendo correctos bajo carga.
- Consultas y reportes grandes se procesan con memoria acotada.
