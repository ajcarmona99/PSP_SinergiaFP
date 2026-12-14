import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

// Programa compeleto con reintentos.
// Servidor va a admitir un modo que va a ser perdida. En ese modo la recibe la primera petición válida, pero omite su respuesta.
public class Ejemplo03_Sesion3Redes_Grabada {
    private static final int MAXIMO = 512;
    private static final int MAX_INTENTOS = 3;

    static String textoDe(DatagramPacket paquete){
        return new String(
                paquete.getData(),
                paquete.getOffset(),
                paquete.getLength(),
                StandardCharsets.UTF_8
        );
    }

    static DatagramPacket paqueteParaRecibir(){
        // Si recibimos 513 bytes, sabemos que no cabe en el límite de 512
        return new DatagramPacket(
            new byte[MAXIMO + 1], MAXIMO + 1
        );
    }

    static void servidor(int puerto, boolean simular) throws IOException {
        try(
                DatagramSocket socket = new DatagramSocket(new InetSocketAddress("127.0.0.1", puerto))
                ) {
            // Cada receive esperara como maximo quince segundos
            socket.setSoTimeout(15_000);

            boolean respuestaOmitida = false;
            System.out.println(
                    "Servidor UDP en " + puerto + "; perdida simulada= " + simular
            );

            // Contamos datagramas recibidos
            for (int numero = 0; numero < 20; numero++){
                DatagramPacket recibido = paqueteParaRecibir();

                try {
                    socket.receive(recibido);
                }catch (SocketTimeoutException e){
                    System.out.println("Fin por inactividad.");
                    return;
                }

                if (recibido.getLength() > MAXIMO){
                    System.out.println("Datagrama demasiado largo.");
                    continue;
                }

                String texto = textoDe(recibido);

                int separador = texto.indexOf('|');
                if (separador < 1){
                    continue;
                }

                String id = texto.substring(0, separador);

                try {
                    UUID.fromString(id);
                }catch (IllegalArgumentException e){
                    // Ignoramos las peticiones sin identificador valido
                    continue;
                }

                String contenido = texto.substring(separador + 1);
                System.out.println(
                        "Recibido ID= " + id + " contenido= " + contenido
                );

                if (simular && !respuestaOmitida){
                    respuestaOmitida = true;
                    System.out.println("Simulacion: no enviamos respuesta");
                    continue;
                }

                String textoRespuesta = id + "|ECO " + contenido;
                byte[] respuesta = textoRespuesta.getBytes(StandardCharsets.UTF_8);

                // Un emisor diferente podria no haber reservado espacio para el prefijo de respuesta
                if (respuesta.length > MAXIMO){
                    respuesta = (id + "|ERROR TAMAÑO").getBytes(StandardCharsets.UTF_8);
                }

                socket.send(
                        new DatagramPacket(
                                respuesta,
                                respuesta.length,
                                recibido.getSocketAddress()
                        )
                );

                System.out.println("Fin: se han recibido 20 datagramas");
            }
        }
    }

    static void cliente(int puerto, String host, String contenido) throws IOException{

        // Un ID por peticion
        String id = UUID.randomUUID().toString();

        byte[] datos = (id + "|" + contenido).getBytes(StandardCharsets.UTF_8);

        if (datos.length > MAXIMO - 4){
            throw new IllegalArgumentException("Texto demasido largo");
        }

        try(
                DatagramSocket socket = new DatagramSocket()
                ) {
            socket.connect(InetAddress.getByName(host), puerto);

            for (int intento = 1; intento <=MAX_INTENTOS; intento++){
                socket.send(new DatagramPacket(datos, datos.length));

                System.out.println("Enviado intento= "+ intento + " ID= " + id);

                while (true){
                    DatagramPacket respuesta = paqueteParaRecibir();
                    socket.receive(respuesta);

                    String texto = textoDe(respuesta);
                    if(!texto.startsWith(id + "|")){
                        continue;
                    }

                    System.out.println("Respuesta = " + texto.substring(id.length() + 1));
                }
            }
        }
    }

    public static void main(String[] args) throws IOException{
        int puerto = 5002;
        switch (args[0]){
            case "cliente":
                cliente(puerto, "localhost", "Hola UDP");
                break;
            case "servidor":
                servidor(puerto, false);
                break;
        }
    }
}
