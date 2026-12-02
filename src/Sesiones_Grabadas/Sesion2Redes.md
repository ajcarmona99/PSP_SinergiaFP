# Objetivo

Hoy vamos a mantener la conexión entre un servidor y un cliente para poder atender varias órdenes.

Además, cuando termine ese cliente, el servidor podrá aceptar el siguiente.

SERVIDOR

Aceptar cliente 1 -> Leer su peticion -> Responder -> Leer otra petición -> Responder -> Cerrar sesión

Aceptar cliente 2 -> Repetir proceso

Aceptar cliente 3 -> Repetir proceso

| Concepto        | Significado en esta clase |
|-----------------| -- |
| Conexión TCP | Canal de comunicación entre cliente y servidor |
| Sesión | Conversación que mantenemos dentro de esa conexión entre cliente y servidor |
| Protocolo | Reglas sobre mensaje, respuestas y finalización |

Nuestro servidor será secuencial. Atiende una sesión y después pasa a la siguiente.

Se puede un hilo por cliente, en este caso no lo realizamos. Mientras está aprendiendo el primero,
todavía no esta leyendo las peticiones.

SUMA entero entero -> OK resultado
MAYUS texto -> OK TEXTO
FIN -> ADIOS
Otra peticion -> ERROR.

1) Interpretar órdenes sin utilizar la red.
2) Leer mensajes completos y limitar su tamaño.
3) Cliente y servidor completos.

# Ejercicio para casa

Se haga un servidor completo que tenga este funcionamiento:

*  UTF-8
* Mensajes terminados en LF o CRLF.
* Máximo de 1024 unidades de longitud por línea.
* Varias peticiones por conexión.
* Hasta tres conexiones atendidas secuencialmente.
* FIN responde adios y termina la sesión.

MAYUS Hola mundo -> OK HOLA MUNDO
MINUS HOLA mundo -> OK gola mundo
PALABRAS uno dos tres -> OK 3
FIN -> ADIOS