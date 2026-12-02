// Tendremos dos bucles con funciones diferentes.
// El bucle del servidor acepta hasta tres clientes.
// El bucle de la sesión lee tanta peticiones como evíe ese cliente, hasta que cierre o envíe FIN.

// Bucle de conexiones: máximo 3
// Bucle de peticiones del cliente actual (SUMA, MAYUS, otra petición, FIN -> ADIOS -> cerrar sesión)

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

// Todos los métodos que hemos incorporado o realizado en los antiguos ejemplos vamos a incorporarlo en métodos totalmente distintos dentro
// de nuestro cliente y de nuestro servidor
public class Ejemplo03_Sesion2Redes_Grabada {

    private static final int MAXIMO = 1024;
    private static final int MAX_CONEXIONES = 3;

    static BufferedReader lector(Socket conexion) throws IOException {
        return new BufferedReader(
          new InputStreamReader(
                  conexion.getInputStream(), StandardCharsets.UTF_8
          )
        );
    }

    static BufferedWriter escritor(Socket conexion) throws IOException{
        return new BufferedWriter(
                new OutputStreamWriter(
                        conexion.getOutputStream(), StandardCharsets.UTF_8
                )
        );
    }

    static String leer(Reader entrada) throws IOException {
        StringBuilder texto = new StringBuilder();

        int caracter;

        while ((caracter = entrada.read()) != -1){
            // LF termina el mensaje
            if (caracter == '\n'){
                return texto.toString();
            }

            // CR solo se acepta si va seguido de LF
            if (caracter == '\r'){
                if (entrada.read() != '\n'){
                    throw new IOException("Final de línea inválido");
                }

                return texto.toString();
            }

            if (texto.length() >= MAXIMO){
                throw new IOException("Mensaje demasiado largo");
            }

            texto.append((char) caracter);

        }

        // EOF con contenido pendiente: faltó el separador
        if (texto.length()!=0){
            throw new EOFException("Mnesaje incompleto.");
        }

        // EOF sin contenido pendiente: cierre sin otro mensaje
        return null;
    }

    static void enviar(BufferedWriter salida, String texto) throws IOException{
        // Aplicamos excatmente las mismas reglas a peticiones y a respuesta
        if (texto.length() > MAXIMO || texto.contains("\n") || texto.contains("\r")){
            throw new IOException("Mensaje no permitido.");
        }

        // Emitimos un final de lineal. El lector admite LF y CRLF
        salida.write(texto);
        salida.write("\n");
        salida.flush();
    }

    static String procesar(String linea){

        // Quitamos los espacios en blanco de los extremos
        String texto = linea.strip();

        // Una linea sin contenido no es una orden valida
        if (texto.isEmpty()){
            return "ERROR COMANDO";
        }

        // Dividimos como maximo en dos partes: por un lado tenemos el comando y por otro tenemos el resto de la peticion
        String[] partes = texto.split("\\s+", 2);

        String comando = partes[0];

        // FIN debe de aparecer sin argumentos
        if (comando.equals("FIN") && partes.length == 1){
            return "ADIOS";
        }

        if (comando.equals("MAYUS") && partes.length == 2){
            return "OK " + partes[1].toUpperCase(Locale.ROOT); //Locale.ROOT evita depender del idioma del equipo
        }

        if (comando.equals("SUMA") && partes.length == 2){
            String[] numeros = partes[1].split("\\s+");
            if (numeros.length != 2){
                return "ERROR ARGUMENTOS";
            }

            try {
                int primero = Integer.parseInt(numeros[0]);
                int segundo = Integer.parseInt(numeros[1]);

                // Convierto antes de sumar. La suma de dos int siempre cabe en un long
                long resultado = (long) primero + segundo;

                return "OK " + resultado;
                // Si intento castear a un entero y no es posible porque el texto no lo es
            }catch (NumberFormatException e){
                return "ERROR ENTERO";
            }
        }

        return "ERROR COMANDO";
    }

    static void atender(Socket conexion) throws IOException{
        // Tiempo de espera de lectura sin datos
        conexion.setSoTimeout(5000);

        BufferedReader entrada = lector(conexion);
        BufferedWriter salida = escritor(conexion);

        String peticion;

        // Reutilizamos el mismo socket para varias peticiones
        while ((peticion = leer(entrada)) != null){
            String respuesta = procesar(peticion);

            enviar(salida, respuesta);

            System.out.println(peticion + " => " + respuesta);

            if (respuesta.equals("ADIOS")){
                return;
            }
        }

        System.out.println("El cliente cerro su salida.");
    }

    static void servidor(int puerto){
        try(
                ServerSocket escucha = new ServerSocket()
                ) {
            // Solo aceptamos conexiones del propio equipo
            escucha.bind(new InetSocketAddress("127.0.0.1", puerto));

            // Maximo de espera de cada accept
            escucha.setSoTimeout(30_000);

            System.out.println("Servidor secuencial en " + puerto + "; maximo " + MAX_CONEXIONES + " conexiones.");

            for (int numero = 1; numero <= MAX_CONEXIONES; numero++){

                Socket conexion;
                try {
                    System.out.println("Esperando conexión " + numero);

                    conexion = escucha.accept();
                }catch (SocketTimeoutException e){
                    System.out.println("Fin por espera agotada en accept");
                    return;
                }

                // Es el bloque donde se atiende completamente al cliente actual antes de volver a ejecutar
                try(conexion) {
                    System.out.println("Cliente: " + conexion.getRemoteSocketAddress());

                    atender(conexion);
                }
            }
        }catch (SocketTimeoutException e){
            System.out.println("Sesión cerrada por espera de lectura.");
        }
        catch (IOException e){
            // Un error de esta sesión no impide aceptar la siguiente conexion
            System.out.println("Sesión cerrada: " + e.getMessage());
        }

        System.out.println("Límite de conexiones alcanzado.");
    }

    static void cliente(int puerto, String host, String[] mensajes) throws IOException{
        try(Socket conexion = new Socket()) {
            conexion.connect(new InetSocketAddress(host, puerto), 3000);

            conexion.setSoTimeout(5000);

            BufferedReader entrada = lector(conexion);
            BufferedWriter salida = escritor(conexion);

            for (String mensaje : mensajes){
                // Peticion completa
                enviar(salida, mensaje);

                // Esperamos una respuesta antes de enviar la siguiente
                String respuesta = leer(entrada);

                if (respuesta == null){
                    throw new EOFException("Servidor cerró antes de responder.");
                }

                System.out.println(mensaje + " => " + respuesta);

                if (respuesta.equals("ADIOS")){
                    break;
                }
            }

            // Si se acaba el array sin FIN, cerramos el socket.
            // El servidor podra dectectar el fin del flujo
        }
    }

    public static void main(String[] args) throws IOException{
        String modo = args[0];
        String puerto = args[1];

        switch (modo){
            case "servidor":
                servidor(Integer.parseInt(puerto));
                break;

            case "cliente":

                String[] mensajes = new String[]{
                        "SUMA 2 3",
                        "MAYUS hola psp",
                        "DESCONOCIDO",
                        "FIN"
                };

                cliente(Integer.parseInt(puerto),"127.0.0.1",mensajes);
        }
    }

}

// Son un total de tres conexiones diferentes. Dentro de cada conexión hemos enviado más de una peticion.
// No hay que confugir el numero de conexiones con el numero de mensajes.
// Una petición incorrecta sigue siendo un mensaje completo del protocolo.
// El servidor responde con una línea de error y vuelve a leer.
// En cambio, una linea demasiado larga o incompleta es un error del formato de comunicación. En este caso cerramos sesión.

// El cliente recibe la respuesta y llega al final de su array. Después cierra el socket.
// El servidor intenta leer otra petición y encuentra el final del flujo. Como no queda texto pendiente, leer devuelve null y la sesion termina.