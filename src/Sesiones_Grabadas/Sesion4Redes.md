# Objetivo

Hemos visto en clases anteriores contenidos como:

* Comunicación TCP
* Lectura de mensajes por líneas.
* Validación de datos.

La novedad de hoy es combinarlos con mensajes XML.

1) Construir y analizar una petición.
2) Generar respuestas y probar error
3) Servidor TCP con dos trabadores.
4) Cliente XML.

# Introducción de ordenes de texto a XML

En sesiones anteriores hemos enviado peticiones como SUMA 20 22. Separamos las palabras y convertiamos
los operandos.

Ahora vamos a representar esto mismo datos mediante XML. Lo enviamos por TCP, el proceso es exactamente el mismo,
pero lo que cambia es la estructura.

SUMA 20 22

<peticion id="1" operacion="SUMA" a="20" b="22"/>

<respuesta id="1" estado="OK" resultado="42"/>

## Distringuir formato

Que un documento sea XML correcto no significa para nosotros que sea una petición válida para nuestro
servidor.

Podría tener otra etiqueta(por ejemplo, c), atributos que no esperamos o números fuera de los límites.

Texto recibido - ¿Es XML bien formado? - ¿Tiene la estrucuta esperada? - ¿Cumple las reglas? - Procesar la peticion

# Ejercicio para casa

Quiero que se amplie que el sevicio para admimtir SUMA RESTA MULTIPLICA.