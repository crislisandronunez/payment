# Guía V5.4 — Seguridad y datos de pago

## Objetivo

Practicar un flujo de pago sin recopilar información que no hace falta y mantener el simulador aislado de los datos y permisos del cliente.

## Sin datos de tarjeta reales

Playment V5 no recibe ni almacena número de tarjeta, CVV, PIN, credenciales bancarias o datos equivalentes. El simulador usa tokens ficticios para seleccionar escenarios.

En una integración real, el procesamiento de datos de tarjeta requiere un proveedor y controles específicos de cumplimiento. Este proyecto no es un sistema certificado ni debe conectarse a instrumentos reales.

## Separar token de pago y token de sesión

- El **token de sesión** identifica al cliente ante Playment y tiene privilegios de acceso.
- El **token de instrumento ficticio** selecciona un escenario del simulador; no autentica al cliente ni autoriza acceso a cuentas.
- La **clave de idempotencia** identifica una intención y no concede permisos.

No reutilices un tipo de token como sustituto de otro.

## Minimización y logs

Persiste solo la referencia ficticia y el resultado de negocio que se necesiten para reproducir el escenario. No registres credenciales, tokens de sesión, cuerpos completos de autenticación o datos de instrumento.

Los logs pueden incluir identificador de pago, tipo de operación, resultado y correlación, siempre que no expongan secretos. Los errores internos del simulador no se devuelven con trazas al cliente.

## Acceso al control del simulador

Las rutas de configuración de resultados y comandos del comercio simulado están deshabilitadas fuera del entorno de pruebas/desarrollo. El usuario cliente no puede elegir una respuesta `APPROVE` ni invocar directamente una operación interna del proveedor.

Las pruebas verifican tanto el control de acceso de V3 como el aislamiento de las capacidades exclusivas del simulador.
