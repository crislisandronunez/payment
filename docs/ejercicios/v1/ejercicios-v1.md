# Ejercicios V1 — Transferencias internas

Estos ejercicios se resuelven durante la implementación de V1, una vez revisada la documentación del proyecto. No requieren una tecnología específica salvo que el ejercicio de API indique lo contrario.

## Guías relacionadas

- [V1.1 — Modelado de dominio e invariantes](../../guias/v1/01-modelado-de-dominio-e-invariantes.md)
- [V1.2 — Dinero y registro contable](../../guias/v1/02-dinero-y-registro-contable.md)
- [V1.3 — API, validación y errores](../../guias/v1/03-api-validacion-y-errores.md)
- [V1.4 — Pruebas de reglas e invariantes](../../guias/v1/04-pruebas-de-reglas-e-invariantes.md)

## A. Dominio y reglas

### Ejercicio 1 — Mapa del dominio

Representa Cliente, Cuenta de billetera, Fuente de fondos simulada, Transferencia y Movimiento contable. Indica qué datos esenciales conoce cada concepto y cómo se relacionan.

**Criterios de validación:** se distingue la transferencia de sus movimientos; cada cliente tiene como máximo una billetera; cada transferencia completada relaciona exactamente un débito y un crédito.

### Ejercicio 2 — Tabla de decisiones

Construye una tabla con las condiciones de una transferencia y su resultado: cuentas inexistentes, misma cuenta, importe inválido, falta de propiedad, saldo insuficiente y operación válida.

**Criterios de validación:** cada condición tiene un resultado inequívoco; los rechazos no crean movimientos; la operación válida completa ambos lados.

### Ejercicio 3 — Invariantes

Escribe las invariantes de V1 como afirmaciones que puedan verificarse antes y después de una operación. Incluye la conservación de fondos al cargar desde la cuenta simulada y al transferir entre clientes.

**Criterios de validación:** las afirmaciones pueden comprobarse con saldos y movimientos; no dependen de una tecnología concreta.

## B. Dinero y registro contable

### Ejercicio 4 — Trazar una transferencia

La fuente simulada comienza con 10 000 unidades menores. Carga 5 000 a la billetera de Ana y 2 000 a la de Bruno. Luego Ana transfiere 1 250 a Bruno. Dibuja todos los movimientos y calcula los saldos finales de las tres cuentas.

**Criterios de validación:** cada operación tiene movimientos equilibrados; Ana termina con 3 750, Bruno con 3 250 y la fuente con 3 000; el total sigue siendo 10 000.

### Ejercicio 5 — Límites y representación numérica

Clasifica estos valores según V1: `"0"`, `"-1"`, `"1250"`, `"01"`, `"1.5"`, `"9223372036854775807"` y `"9223372036854775808"`. Verifica también una transferencia cuyo crédito haría superar el saldo máximo de la cuenta destino.

**Criterios de validación:** solo se aceptan cadenas decimales canónicas positivas dentro del límite definido en V1.2; no se redondea ni se desborda; cualquier rechazo deja saldos y ledger sin cambios.

### Ejercicio 6 — Historial frente a saldo

Dado un conjunto de débitos y créditos de una cuenta, calcula el saldo y detecta si los movimientos disponibles violan alguna regla de V1.

**Criterios de validación:** el resultado se obtiene del historial y se identifican débitos/créditos sin pareja o un saldo negativo.

## C. API y validación

### Ejercicio 7 — Implementar el contrato de transferencia

Implementa las rutas y formatos fijados en la guía V1.3 para crear y consultar una transferencia, consultar un saldo y recorrer el historial de movimientos. No inventes rutas ni códigos de respuesta alternativos.

**Criterios de validación:** los campos, tipos, estados HTTP y códigos de error coinciden con la guía; la identidad proviene del principal del servidor; no se afirma éxito si no se registraron ambos movimientos.

### Ejercicio 8 — Revisión de una solicitud

Para cada caso del Ejercicio 2, especifica qué debe devolver la API y qué estado financiero debe observarse después.

**Criterios de validación:** los rechazos no cambian saldos ni historial; un cliente no puede operar una cuenta ajena; la respuesta no expone información privada innecesaria.

## D. Pruebas

### Ejercicio 9 — Pruebas de límites

Define pruebas para una transferencia por el saldo exacto, por un importe menor y por un importe apenas superior al saldo.

**Criterios de validación:** las dos primeras se completan correctamente; la última se rechaza sin modificar ninguna cuenta.

### Ejercicio 10 — Pruebas de fondos simulados

Intenta cargar una billetera desde la fuente por un importe permitido y por otro superior a su saldo.

**Criterios de validación:** la carga válida mueve fondos con movimientos equilibrados; la carga excesiva se rechaza sin cambios parciales.

### Ejercicio 11 — Rechazo sin efectos

Para cada tipo de rechazo de V1, captura saldos e historial antes y después de la solicitud.

**Criterios de validación:** las diferencias son cero; no basta con verificar solamente el mensaje devuelto.

### Ejercicio 12 — Prueba integradora V1

Prepara un escenario con al menos tres billeteras y varios movimientos. Ejecuta transferencias válidas y rechazadas; al final verifica todas las invariantes financieras.

**Criterios de validación:** los saldos coinciden con el historial, ningún saldo es negativo, cada transferencia completada tiene su par contable y los fondos totales se conservan.

## Autoevaluación

Antes de avanzar a V2, deberías poder explicar sin depender del código:

- por qué el dinero no se representa con punto flotante;
- qué diferencia hay entre una transferencia y sus movimientos contables;
- por qué débito y crédito deben aplicarse juntos;
- cómo comprobar que un rechazo no produjo efectos;
- qué capacidades se dejan fuera de V1 y por qué.
