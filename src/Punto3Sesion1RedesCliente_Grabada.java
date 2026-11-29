import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class Punto3Sesion1RedesCliente_Grabada {
    public static void main(String[] args) {
        try(
                Socket conexion = new Socket();
                ) {

            // Dirección y el puerto de nuestro servidor
            InetSocketAddress destino = new InetSocketAddress("127.0.0.1", 5000);

            // Intetamos conectar con un límite de tres segundos
            conexion.connect(destino, 3000);

            System.out.println("Cliente conectado");
        }catch (IOException e){
            System.err.println("Error del cliente: " + e.getMessage());
        }
    }
}

// El cliente necesita conocer el puerto del servidor, que en este ejemplo es 5000.
// No necesita utilizar también el puerto local de 5000. El propio le asigna normalmente un puerto disponible.
// Desde el cliente, el remoto es el servidor. Desde el servidor, el remoto es el cliente.


// Estos programas acepta una conexión y terminan. No hay un bucle alrededor de accept().
// Los bloques try cuerrab kis recyrsis al salir, tanto si el trabajo termina normalmente como si aparece una excepción.


