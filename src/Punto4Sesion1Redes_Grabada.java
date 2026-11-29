// Vamos a convertir el programa anterior que teniamos en un servidor eco.
// El cliente escribe primero. El servidor lee, construye una respuesta y la envía. Por último, el cliente lee esa respuesta.

// CLIENTE                    SERVIDOR
// escribir ------------------> leer
// leer <---------------------- escribir

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

// Socket --- getInputStream() -> InputStreamReader: bytes(caracteres UTF-8) -> BufferedReader(lectura de líneas)
// Socket --- getOutputStream() -> OutputStreamWriter: caracteres(bytes UTF-8) -> BufferedWriter (escritura de texto)
public class Punto4Sesion1Redes_Grabada {

    private static final int PUERTO = 5000;

    static BufferedReader lector(Socket conexion) throws IOException {
        // Interpretamos los bytes recibidos como texto UTF-8
        return new BufferedReader(
          new InputStreamReader(
                  conexion.getInputStream(), StandardCharsets.UTF_8
          )
        );
    }

    static BufferedWriter escritor(Socket conexion) throws IOException{
        // Convertimos el texto enviado en bytes UTF-8
        return new BufferedWriter(
                new OutputStreamWriter(
                        conexion.getOutputStream(), StandardCharsets.UTF_8
                )
        );
    }

    static void enviar(BufferedWriter salida, String mensaje) throws IOException{
        // Un mesnaje solo debe de ocupar una línea
        if (mensaje.contains("\n") || mensaje.contains("\r")){
            throw new IllegalArgumentException("El mensaje no puede contener saltos de línea.");
        }

        // Escribimos el texto
        salida.write(mensaje);

        // Añadimos el delimitador que espera el readLinea
        salida.newLine();

        // Forzamos el envío de los caracteres pendientes
        salida.flush();
    }

    static void servidor() throws IOException{
        // Este recurso se cerrará automáticamente al salir del try
        try(
                ServerSocket escucha = new ServerSocket()
        ) {

            // Escuchamos solo en la interfaz local y en el puerto 5000
            escucha.bind(new InetSocketAddress("127.0.0.1", PUERTO));

            System.out.println("Servidor escuchando en " + escucha.getLocalSocketAddress());

            System.out.println("Esperando un cliente...");

            // accept bloquea lo que es el proceso hasta que llega una conexión
            try(Socket conexion = escucha.accept()) {

                BufferedReader entrada = lector(conexion);
                BufferedWriter salida = escritor(conexion);

                // Esperamos una linea del cliente
                String mensaje = entrada.readLine();

                if (mensaje == null){
                    // El cliente ha cerrado su slida sin enviar otra línea
                    System.out.println("Cliente cerro su mensaje");
                    return;
                }

                System.out.println("Recibido: " + mensaje);

                // Responde una linea
                enviar(salida, "ECO "  + mensaje);
            }


        }
    }

    static void cliente(String mensaje) throws IOException{
        try(
                Socket conexion = new Socket();
        ) {

            // Dirección y el puerto de nuestro servidor
            InetSocketAddress destino = new InetSocketAddress("127.0.0.1", PUERTO);

            // Intetamos conectar con un límite de tres segundos
            conexion.connect(destino, 3000);

            BufferedWriter salida = escritor(conexion);
            BufferedReader entrada = lector(conexion);

            // El cliente envia antes de esperar la respuesta
            enviar(salida, mensaje);

            String respuesta = entrada.readLine();

            if (respuesta == null){
                throw new EOFException("El servidor cerró sin responder,");
            }

            System.out.println("Respuesta: " + respuesta);
        }
    }

    public static void main(String[] args) throws IOException{
        switch (args[0]){
            case "servidor":
                servidor();
                break;

            case "cliente":
                cliente("Hola PSP");
                break;

            default:
                throw new IllegalArgumentException("Modo desconocido");
        }
    }
}

// Los socket utilizan UTF-8. Es importante que tanto el servidor como el cliente acuerden la codificación.
// Las comillas de la terminal permiten pasar toda la frase como un único argumento. Las comillas no forman parte del mensaje
// que recibe java.

// write() -> escribe el contenido.
// newLinea() -> añade el seprador que permite a readLinea() reconocer una línea completa.
// flush() -> vacía el búfer de escritura hacia el proceso que este apuntando. No signifca que otra programa ya haya leído o
// procesado el mensaje.

// Si falta el salto de línea y mantenemos el flujo abierto, el receptor puede seguir esperando.
// Si añadimos el salto pero no vacíamos el bufér, el resultado puede quedarse pendiente en el escritor.
