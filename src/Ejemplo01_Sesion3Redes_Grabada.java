import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

// Es un programa que solo envía un mensaje del cliente al servidor. Todavía no tenemos respuesta.
// Cliente -> Texto "Hola UDP" -> Codificar en utf-8 -> send() con un datagrama.
// Servidor -> Recibirlo(receive) -> Leer los bytes recibidos -> Convertirlos a texto UTF-8.
//
// El servidor no utiliza accept(). Abre un socket UDP en un puerto y espera datagramas con receive().
// El cliente crea un paquete que contiene los datos y el destino. Después lo envía con send.
public class Ejemplo01_Sesion3Redes_Grabada {
    private static final int PUERTO = 5002;

    static void servidor() throws IOException {
        // Abrimos un socket UDP asociado a la dirección local y al puerto
        try(
                DatagramSocket socket = new DatagramSocket(new InetSocketAddress("127.0.0.1", PUERTO))
                ) {
            System.out.println("Esperando un datagrama...");

            // Reservamos espacio para recibir datos
            byte[] buffer = new byte[512];

            // El paquete de receotpción indica donde guardar los bytes
            DatagramPacket recibido = new DatagramPacket(buffer, buffer.length);

            // Esperamos hasta recibir un datagrama
            socket.receive(recibido);

            // Convertimos unicamente la zona realmente recibida
            String mensaje = new String(
                    recibido.getData(),
                    recibido.getOffset(),
                    recibido.getLength(),
                    StandardCharsets.UTF_8
            );

            System.out.println("Mensaje: " + mensaje);

            // receive también nos informa de quien lo ha recibido
            System.out.println(
                    "Remitente: " + recibido.getSocketAddress()
            );

            System.out.println(
                    "Bytes recibidos: " + recibido.getLength()
            );
        }


    }

    static void cliente(String mensaje) throws IOException{
        // Convertimos en texto a bytes a UTF-8
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

        // Mantenemos los mensajes dentro del límite de espacio
        if (datos.length > 512){
            throw new IllegalArgumentException(
              "Máximo 512 bytes."
            );
        }

        try(
                DatagramSocket socket = new DatagramSocket()
                ) {
            InetAddress destino = InetAddress.getByName("127.0.0.1");

            // El paquete de envío incluye datosm dirección y puerto.
            DatagramPacket envio = new DatagramPacket(
                    datos,
                    datos.length,
                    destino,
                    PUERTO
            );

            socket.send(envio);

            System.out.println(
                    "Datagrama enviado: " + datos.length + " bytes."
            );
        }
    }

    public static void main(String[] args) throws IOException{
        switch (args[0]){
            case "servidor":
                servidor();
                break;
            case "cliente":
                cliente("Hola UDP");
                break;
            default:
                throw new IllegalArgumentException(
                        "Modo desconocido."
                );
        }
    }
}

// El array tiene una capacidad de 512 bytes, pero eso en este caso no significa que hayamos recibido 512.
// Debemos utilizar el desplazamiento y la longitud que indica el paquete,

// En UDP enviamos bytes. Por eso, para limitar el tamaño, comprobamos el array obtenido después de codificar.
// En este servidor utiliza un buffer de 512 bytes. Si otro programa enviara algo mayor, podría recibir el memsaje pero podria
// verse truncado. Mas adelante resrvaremos un byte adicional, que es la practica correcta, para detectar que se ha superado
// nuestro límite.