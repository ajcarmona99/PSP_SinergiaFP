import java.net.InetAddress;
import java.net.UnknownHostException;

// nombre frente a una dirección
// Una aplicación puede recibir una dirección como 127.0.0.1, pero también un nombre como localhost.
// Resolver un nombre significa obtener las direcciones asociadas a él.
// La resolución puede utilizar la configuración local del sistema y servicios de nombres. No toda resolución
// implica necesariamente una consulta DNS a Internet.
public class Punto2Sesion1Redes_Grabada {
    public static void main(String[] args) {
        // Tomamos el nombre del que queremos resolver la dirección IP mediante los argumentos del main
        // que vamos a tener que llamar a partir de lo que es el proceso
        String nombre = args[0];

        try {
            // Un nombre de dominio puede estar asociado a más de una dirección
            InetAddress[] direcciones = InetAddress.getAllByName(nombre);

            System.out.println("Nombre consultado: " + nombre);

            // Mostramos toas las direcciones encontradas para ese nombre
            for (InetAddress direccion : direcciones){
                System.out.println("Dirección: " + direccion.getHostAddress());
            }
        }catch (UnknownHostException e){
            // No se ha podido obtener una dirección para ese nombre
            System.err.println("No se pudo resolver: " + nombre);
        }
    }
}

// Si llamamos al proceso pasando como argumentos el localhost, me aparece una dirección IPv4 que es la 127.0.0.1.
// Y también me aparece una dirección IPv6 que es la 0:0:0:0:0:0:0:1.
// Obtener una dirección no demuestra que haya un servidor escuchando en ella. Resolver un nombre y establecer una
// conexión son operaciones distintas.
// Nombre -> Resolución -> Dirección IP -> Intento de conexión a un puerto.
// Para todo el resto de la clase usanremos 127.0.0.1, evitando que la elección entre direcciones IPv4 y IPv6 complique
// la demostración.