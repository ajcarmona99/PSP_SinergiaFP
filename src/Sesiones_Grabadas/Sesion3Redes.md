# Contenido

1) Enviar y recibir un datagrama.
2) Responder al remitente.
3) Identificadores y programa completo.

# De TCP a UDP
## Recordar TCP

En las sesiones anteriores utilizamos TCP. El servidor tenía un ServerSocket, que esperaba con accept() las
conexiones al servidor y obtenía un socket para comunicarse un cliente.

TCP nos poroporcuona un flujo de bytes. Por eso añadimos saltos de línea para separar nuestros mensajes.

Con UDP vamos a enviar datagramas. Cada envío representa uuna unidad de datos que el receptor recibe como un dtagrama.

TCP

Cliente ====== conexion ======= Servidor
                flujo de bytes

UDP

Emisor ---- datagrama1 -> Receptor
Emisor ---- datagrama2 -> Receptor
Emisor ---- datagrama3 -> Receptor

## Diferencias entre TCP y UDP

* Forma de transporte -> Flujo de bytes -> Datagramas.
* Establecimiento de conexion -> Si (accept) -> No tiene un establecimiento equivalente al de TCP.
* Entrega y orden -> TCP incorpora mecanismos para entrega ordenada y retransmisión -> UDP no garantiza entregam orden ni ausencia de suplicados.
* Separación los mensajes -> Lo define la aplicación -> Los datagramas conservan sus límites.
* Clases principales -> Socket, ServerSocket -> DatagramSocket, DatagramPacket.

UDP no garantiza que un datagrama llegue. Tampoco garantiza que varios datagramas lleguen en el orden de envío.

Si nuestra aplicación necesita una confirmación, un reintento o un identificador, tendremos que definirlo en nuestro protocolo.

Evita siempore el UDP como "el más rápido".

* DatagramSocket -> Es el extremo desde el que enviamos y recibimos datagramas.
* DatagramPacket -> Representa el datagrama: contiene un array de bytes y, según la operación, información sobre el destino
y el remitente.

# Ejercicio para casa

Partiendo de lo visto en clasem crease un cliente que debe consultar la temperatura de uan ciudad.

Formato del datagrama:

identificador|ciudad

El servidor respondera con el mismo identificador: 

identificador|OK temperatura