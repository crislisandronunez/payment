# Guía V3.4 — Modelado de amenazas y pruebas de seguridad

## Objetivo

Identificar qué debe proteger Playment, por dónde puede intentarse el acceso y qué pruebas dan evidencia de que los controles funcionan.

## Modelo de amenazas

Para cada flujo:

1. Identifica los activos: saldo, ledger, credenciales, sesiones y datos de cliente.
2. Marca los límites de confianza: cliente/API, API/base de datos y configuración/secretos.
3. Enumera amenazas plausibles: robo o abuso de sesión, acceso a recursos ajenos, fuerza bruta, inyección, filtración por errores o logs.
4. Asigna controles preventivos, detección y respuesta.
5. Define pruebas observables para cada control.

No todas las amenazas requieren una arquitectura nueva. Los controles deben ser proporcionales al servicio simulado, pero las invariantes financieras no se relajan.

## Matriz de autorización

Prueba al menos estas combinaciones:

- sin token: no puede acceder a recursos privados;
- token inválido, expirado o revocado: no puede acceder;
- cliente A y recurso de A: acceso permitido según la regla;
- cliente A y recurso de B: acceso denegado sin filtrar datos de B;
- cliente autenticado y cuenta de fondos simulada: acceso denegado;
- cliente A intenta ordenar una transferencia desde la cuenta de B: operación rechazada y sin cambios financieros.

## Pruebas de autenticación

Comprueba registro con correo duplicado, contraseña incorrecta, token generado, expiración, revocación y reutilización del token después del cierre de sesión. Los fallos de login no deben distinguir correo inexistente de contraseña incorrecta.

Verifica también que ninguna respuesta o registro contenga el valor de contraseña, el hash de contraseña o el token.

## Pruebas de entradas y seguridad

Prueba campos inesperados, entradas malformadas, tamaños excesivos y caracteres especiales. Asegura que las consultas sigan parametrizadas y que ninguna entrada pueda cambiar titularidad o privilegios.

Los tests de seguridad deben comprobar resultados y efectos financieros: un acceso denegado no genera transferencia ni movimientos.

## Pruebas automatizadas y manuales

Combina pruebas unitarias de políticas, integración de autenticación con la base persistente de V2 y pruebas de API con distintos usuarios. Un escáner automatizado puede encontrar dependencias vulnerables, pero no reemplaza la matriz de autorización ni el razonamiento sobre reglas de negocio.

Las pruebas de concurrencia, idempotencia y límites distribuidos se dejan para las versiones que introducen esos comportamientos.
