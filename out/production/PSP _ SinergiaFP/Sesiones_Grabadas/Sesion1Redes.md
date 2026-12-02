# Contenidos

1) Repaso: Dirección IP, puerto, cliente, servidor y el protocolo TCP.
2) Resolver un nombre con una clase denominada InetAddress (DNS).
3) Establecer una conexión de un cliente a un servidor.
4) Enviar texto desde el cliente o servdidor y recibir una respuesta.
5) Programa unidicado, argumentos y errores.

# Introducción

En la UD1 cuando comunicábamos un proceso padre con un proceso hijo, utilizábamos sus flujos de entrada y salida.

Ahora vamos a comunicar dos programas mediante red. No es necesario que uno arranque al otro: lo ejecutaremos de forma 
independiente.

Para comunicarse, el cliente debe saber a qué dirección y a que puerto debe conectarse.

* Dirección IP -> Dirección utilizada para llegar a un interfaz o a un equipo.
* Puerto -> Número utilizado para identificar un punto de comunicación.
* Cliente -> Inicia la conexión.
* Servidor -> Escucha y acepta las conexiones.
* Socket -> Extremo de una comunicación.

# Ejemplo local (vamos a estar trabajandolo durante esta unidad didáctica en todo momento)

proceso cliente --- conexión TCP --- Proceso servidor (escuchando en el 127.0.0.1:5000)

La dirección 127.0.0.1 pertenece a la interfaz del bucle local. Nos permite comunicarnos dentro del mismo equipo.

Tenemos ambos programas tanto el servidor como el cliente que están en el mismo ordenador, son procesos distintos y
siempre se van a comunicar mediante sockets.

El servidor de esta unidad didáctica solo escuchará en 127.0.0.1. Por tanto, otro ordenador no podrá conectarse a él
usando la dirección de red del equipo.

TCP proporciona una secuencia ordenada de bytes mientras la conexión funciona y permite detectar determinados errores
de comunicación.

Pero no sabé que significa nuestro mensaje ni dónde termina. Nosotros vamos a tener que definir el formato.

El protocolo que vamos a utilizar en esta sesion es el siguiente:

* Texto codificado en UTF-8.
* Un mensjae por línea.
* El cliente envía una línea.
* El servidor responde una línea.
* Después se cierra la conexión.

¿Una llamada a write() equivale un mensaje TCP que llegará entero en una sola lectura?

No. TCP transporta un fluja de bytes. Por eso necesitamos un delimitador, que hoy será el final de línea.

# Ejercicio para casa

El cliente enviará una única petición con este formato:

SALUDO nombre

El servidor responderá:

HOLA nombre

1) Trabajar con una conexión TCP local en el puerto 5000.
2) Enviar y recibir texto en UTF-8.
3) El cliente enviará una línea y esperará una respuesta.
4) El nombre puede contener espacio.
5) El servidor debe eliminar los espacios de los extremos del nombre.
6) Una petición sin nombre devolverá ERROR NOMBRE.
7) Una operación distinta de SALUDO devolverá ERROR OPERACION.
8) Utilizar tiempo de espera conexión.

