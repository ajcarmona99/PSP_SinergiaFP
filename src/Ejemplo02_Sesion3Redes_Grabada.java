// Ahora el servidor lo que va a devolver:
// ECO Hola UDP

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// El paquete que en este caso es recibido contiene la dirección y el puerto del emitor.
// No tenemos que escribir de antemano el puerto del cliente. Utilizamos la dirección que nos proporciona el paquete.
public class Ejemplo02_Sesion3Redes_Grabada {

    private static final int PUERTO = 5002;
    private static final int MAXIMO = 512;

    static String textoDe(DatagramPacket paquete){
        return new String(
          paquete.getData(),
          paquete.getOffset(),
          paquete.getLength(),
          StandardCharsets.UTF_8
        );
    }

    static void servidor() throws IOException {
        try(
                DatagramSocket socket = new DatagramSocket(new InetSocketAddress("127.0.0.1", PUERTO))
                ) {
            System.out.println("Servidor UDP esperando...");

            // Un byte extra que permite detectar que se superó el límite
            byte[] buffer = new byte[MAXIMO + 1];

            DatagramPacket recibido = new DatagramPacket(buffer, buffer.length);

            socket.receive(recibido);

            if (recibido.getLength() > MAXIMO){
                System.out.println("Datagrama demasiado largo.");
                return;
            }

            String mensaje = textoDe(recibido);

            byte[] respuesta = ("ECO " + mensaje).getBytes(StandardCharsets.UTF_8);

            if(respuesta.length > MAXIMO){
                respuesta = "ERROR TAMAÑO".getBytes(StandardCharsets.UTF_8);
            }

            // Respondemos a la dirección del datagrama recibido
            DatagramPacket envio = new DatagramPacket(
                    respuesta,
                    respuesta.length,
                    recibido.getSocketAddress()
            );

            socket.send(envio);
            System.out.println("Respuesta enviada.");
        }
    }

    static void cliente(String mensaje) throws IOException{
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

        // Reservamos cuatros byes para el prefijo de nuestro mensaje "ECO "
        if (datos.length > MAXIMO - 4){
            throw new IllegalArgumentException("Texto demasiado largo");
        }

        try (
                DatagramSocket socket = new DatagramSocket()
                ){
            // En un socket UDP, connect fija el extremo recomoto.
            // No establece una conexión TCP ni confirma que exista servidor.
            socket.connect(
                    InetAddress.getByName("127.0.0.1"),
                    PUERTO
            );

            // No esperamos indefinidamente una respuesta
            socket.setSoTimeout(2000);

            // Al estar conectado el socket UDP, no repetimos el destino
            socket.send(
                    new DatagramPacket(datos, datos.length)
            );

            DatagramPacket respuesta = new DatagramPacket(
                    new byte[MAXIMO + 1], MAXIMO + 1
            );

            socket.receive(respuesta);

            if (respuesta.getLength() > MAXIMO){
                throw new IOException(
                        "Respuesta demasiado larga."
                );
            }

            System.out.println("Respuesta: " + textoDe(respuesta));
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
                throw new IllegalArgumentException("Modo desconocido.");
        }
    }
}

// En este caso no hemos utilizado readLine(), newLine() ni flush.
// El limite del mensaje nos los proporciona el datagrama. Enviamos un paquete y recibimos un paquete.
// Eso no significa que podamos enviar cualquier tamaño ni que la entrega esté garantizada.

// En UDP, connect() fija el destino y restringe la operación al extremo remoto seleccionado.
// No realiza el establecimiento de conexión TCP ni garantiza que el servidor esté escuchando.