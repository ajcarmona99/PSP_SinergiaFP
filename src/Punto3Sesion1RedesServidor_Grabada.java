// ServerSocket -> Mantener un punto de escucha.
// bind() -> Asociar la escucha a una dirección y a un puerto.
// accept() -> Espera una conexión y devuelve un Socket.
// Socket.connect() -> Iniciar la conexión desde el cliente.

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

// El serverSocket y el socket de conexión tiene funciones distintas.
// El primero acepta conexiones. El segundo intercambia datos con un cliente concreto.
public class Punto3Sesion1RedesServidor_Grabada {
    public static void main(String[] args) {
        // Este recurso se cerrará automáticamente al salir del try
        try(
                ServerSocket escucha = new ServerSocket()
                ) {

            // Escuchamos solo en la interfaz local y en el puerto 5000
            escucha.bind(new InetSocketAddress("127.0.0.1", 5000));

            System.out.println("Servidor escuchando en " + escucha.getLocalSocketAddress());

            System.out.println("Esperando un cliente...");

            // accept bloquea lo que es el proceso hasta que llega una conexión
            try(Socket conexion = escucha.accept()) {
                System.out.println("Conexión aceptada");
            }

            // Aqui todavía no enviamos datos.
            // Al salir del try se cierra la conexión por completo.
        }catch (IOException e){
            System.err.println("Error de servidor: " + e.getMessage());
        }
    }
}
