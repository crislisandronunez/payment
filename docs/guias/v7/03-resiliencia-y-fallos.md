# Guía V7.3 — Resiliencia y fallos del proveedor

## Objetivo

Limitar el impacto de fallos externos sin convertir indisponibilidad o incertidumbre en un éxito financiero falso.

## Timeouts

Los valores siguientes son la configuración base para ejercicios V7; se ajustarán con mediciones en V8:

- timeout de una llamada al simulador: 2 segundos;
- máximo de reintentos de una operación segura: 3 intentos totales (el inicial y hasta 2 reintentos);
- espera exponencial inicial de 100 ms, con jitter y tope de 1 segundo;
- circuit breaker: abre después de 5 fallos transitorios consecutivos dentro de 30 segundos, permanece abierto 15 segundos y en semia-abierto permite una llamada de prueba;
- bulkhead: máximo de 5 llamadas simultáneas al proveedor simulado.

Al vencer el timeout:

- si se sabe que la solicitud no salió o que el proveedor no la procesó, el resultado es una falla sin efecto;
- si la solicitud pudo procesarse, el resultado es desconocido;
- nunca se deduce `DECLINED` solo porque se agotó el timeout.

El simulador permite probar ambos casos.

## Reintentos seguros

Reintenta solo fallos transitorios confirmados sin efecto y conserva la misma referencia idempotente externa para esa operación. Esa referencia, generada por Playment, es distinta de la clave de solicitud del cliente. Usa un máximo acotado, espera exponencial y jitter para evitar sincronizar muchas solicitudes.

No reintentes automáticamente:

- rechazos de negocio;
- resultados desconocidos mediante una referencia externa nueva;
- una nueva intención del cliente para intentar resolver una operación previa de resultado desconocido.

Para un resultado desconocido, consulta el estado o espera la conciliación usando la referencia existente.

## Circuit breaker

Un circuit breaker evita seguir llamando a un proveedor que está fallando:

- **Cerrado:** permite llamadas y registra resultados.
- **Abierto:** falla rápido y no envía nuevas llamadas.
- **Semia abierto:** permite una prueba controlada para comprobar recuperación.

El breaker abierto no simula aprobación ni rechazo. Si el comando todavía no fue aceptado, no se reserva la clave de solicitud. Si una operación ya aceptada espera un reintento, no tiene efecto nuevo en el proveedor y puede reintentarse cuando el servicio vuelva a estar disponible, manteniendo su referencia externa.

## Bulkhead

Limita las llamadas concurrentes al proveedor para que un proveedor lento no consuma todos los hilos o conexiones de Playment. Con el límite base de cinco llamadas en vuelo, un comando aún no aceptado falla antes de enviar la operación y no reserva la clave de solicitud. Los reintentos de un workflow ya aceptado conservan su identidad externa.

## Degradación segura

Si el proveedor no está disponible, Playment puede responder con indisponibilidad o conservar un workflow pendiente según el momento del fallo. No devuelve aprobación simulada, no captura localmente como sustituto y no modifica saldos.

El detalle de límites y métricas se calibrará con las pruebas de carga de V8; la regla de negocio invariable es no inventar resultados.
