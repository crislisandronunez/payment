# Ejercicios V1 — Transferencias internas

Estos ejercicios desarrollan el dominio, los casos de uso de Application y las reglas de V1. El contrato HTTP también se define en esta versión. Los casos de uso se verifican con pruebas unitarias; los ejercicios que requieren conservar estado entre solicitudes se ejecutan end-to-end desde V2, cuando existe persistencia durable. V1 no usa un repositorio en memoria como sustituto de la base de datos.

## Guías relacionadas

- [V1.1 — Modelado de dominio e invariantes](../../guias/v1/01-modelado-de-dominio-e-invariantes.md)
- [V1.2 — Dinero y registro contable](../../guias/v1/02-dinero-y-registro-contable.md)
- [V1.3 — API, validación y errores](../../guias/v1/03-api-validacion-y-errores.md)
- [V1.4 — Pruebas de reglas e invariantes](../../guias/v1/04-pruebas-de-reglas-e-invariantes.md)

## A. Dominio y reglas

### Ejercicio 1 — Mapa del dominio

Representa Cliente, Cuenta de billetera, Fuente de fondos simulada, Transferencia y Movimiento contable. Identifica también los value objects monetarios propios de Account, Transfer y Ledger, qué representa cada uno y cómo se relacionan con esos conceptos.

**Criterios de validación:** se distingue la transferencia de sus movimientos; cada cliente tiene como máximo una billetera; cada transferencia completada relaciona exactamente un débito y un crédito; no se introduce un módulo monetario compartido.

### Ejercicio 2 — Tabla de decisiones

Construye una tabla con las condiciones de una transferencia y su resultado: cuentas inexistentes, misma cuenta, importe inválido, falta de propiedad, saldo insuficiente y operación válida.

**Criterios de validación:** cada condición tiene un resultado inequívoco; los rechazos no crean movimientos; la operación válida completa ambos lados.

### Ejercicio 3 — Invariantes

Escribe las invariantes de V1 como afirmaciones que puedan verificarse antes y después de una operación. Incluye la conservación de fondos al cargar desde la cuenta simulada y al transferir entre clientes.

**Criterios de validación:** las afirmaciones pueden comprobarse con saldos y movimientos; no dependen de una tecnología concreta.

## B. Dinero y registro contable

### Ejercicio 4 — Trazar una transferencia

La fuente simulada comienza con 100.00. Carga 50.00 a la billetera de Ana y 20.00 a la de Bruno. Luego Ana transfiere 12.50 a Bruno. Dibuja todos los movimientos y calcula los saldos finales de las tres cuentas.

**Criterios de validación:** cada operación tiene movimientos equilibrados; Ana termina con 37.50, Bruno con 32.50 y la fuente con 30.00; el total sigue siendo 100.00.

### Ejercicio 5 — Límites y representación numérica

Clasifica estos valores según V1: `"0.00"`, `"-1.00"`, `"12.50"`, `"01.00"`, `"1.5"`, `"1.500"` y `"0.01"`. Verifica que los importes no se redondean y que los saldos nunca quedan negativos.

**Criterios de validación:** solo se aceptan cadenas decimales canónicas positivas con exactamente dos posiciones decimales para una transferencia; no se redondea; cada value object conserva importe y moneda; cualquier rechazo deja saldos y ledger sin cambios.

### Ejercicio 6 — Historial frente a saldo

Dado un conjunto de débitos y créditos de una cuenta, calcula el saldo y detecta si los movimientos disponibles violan alguna regla de V1.

**Criterios de validación:** el resultado se obtiene del historial y se identifican débitos/créditos sin pareja o un saldo negativo.

## C. API y validación

### Ejercicio 7 — Definir el contrato de transferencia

Revisa y documenta las rutas y formatos fijados en la guía V1.3 para crear y consultar una transferencia, consultar un saldo y recorrer el historial de movimientos. Relaciona cada operación con su caso de uso de Application. La ejecución end-to-end con estado durable se realiza al implementar la persistencia en V2; no crees un almacenamiento en memoria para simularla.

**Criterios de validación:** los campos, tipos, estados HTTP y códigos de error coinciden con la guía; se distingue el contrato de su ejecución; no se afirma éxito si no se registraron ambos movimientos.

### Ejercicio 8 — Revisión de una solicitud

Para cada caso del Ejercicio 2, especifica qué debe devolver la API, qué resultado produce el caso de uso y qué estado financiero debe observarse después. En V1 se resuelve con análisis del contrato y pruebas unitarias de Application; la prueba HTTP con estado persistido se ejecuta en V2.

**Criterios de validación:** los rechazos no cambian saldos ni historial; un cliente no puede operar una cuenta ajena; la respuesta no expone información privada innecesaria.

## D. Pruebas

### Ejercicio 9 — Pruebas de límites

Define pruebas para una transferencia por el saldo exacto, por un importe menor y por un importe apenas superior al saldo.

**Criterios de validación:** las dos primeras se completan correctamente; la última se rechaza sin modificar ninguna cuenta.

### Ejercicio 10 — Pruebas de fondos simulados

Calcula una carga desde la fuente simulada por un importe permitido y otra por un importe superior a su saldo. La ejecución del flujo con estado conservado se realiza en V2.

**Criterios de validación:** el escenario válido debita la fuente y acredita la billetera por el mismo importe; el escenario excesivo se rechaza sin efectos. La ejecución con estado conservado corresponde a V2.

### Ejercicio 11 — Rechazo sin efectos

Para cada tipo de rechazo de V1, describe qué saldos e historial deberían observarse antes y después. Las pruebas unitarias de dominio pueden usar datos temporales; la verificación HTTP/persistente se realiza en V2.

**Criterios de validación:** las diferencias son cero; no basta con verificar solamente el mensaje devuelto.

### Ejercicio 12 — Integración de flujos V1 (ejecución en V2)

Prepara un escenario con al menos tres billeteras y varios movimientos. Define transferencias válidas y rechazadas y las invariantes que debe verificar la prueba. Ejecuta el flujo end-to-end después de incorporar la persistencia de V2; no uses almacenamiento en memoria para conservar el estado.

**Criterios de validación:** los saldos coinciden con el historial, ningún saldo es negativo, cada transferencia completada tiene su par contable y los fondos totales se conservan.

## Autoevaluación

Antes de avanzar a V2, deberías poder explicar sin depender del código:

- por qué el dinero se representa con `BigDecimal` de escala 2 y no con punto flotante binario;
- qué encapsula cada value object monetario y por qué cada módulo define el suyo;
- qué diferencia hay entre una transferencia y sus movimientos contables;
- por qué débito y crédito deben aplicarse juntos;
- cómo comprobar que un rechazo no produjo efectos;
- qué capacidades se dejan fuera de V1 y por qué.
