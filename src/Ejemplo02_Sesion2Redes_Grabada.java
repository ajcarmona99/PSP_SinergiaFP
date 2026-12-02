// Hay un límere que utilizamos en la parte de servidores que es el readLine(). Es cómo, pero no impone un tamaño máximo.
// Hoy vamos a leer carácter a carácter para controlar el tamaño y exigir un final de línea.

// Reglas:
// Aparecer LF: \n  -> Mensaje terminado
// Aparece CRLF: \r\n -> Mensaje terminado
// Aparece CR sin LF -> Error
// Se supera el tamaño permitido -> Error
// El flujo termina sin texto pendiente -> null
// El flujo termina con texto sin final de línea -> Error de mensaje incompleto

import java.io.EOFException;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

// null no es lo mismo que una cadena vacía. Una línea vacía termina correctamente y produce "". null indica que no hay otro mensaje porque el flujo a terminado
public class Ejemplo02_Sesion2Redes_Grabada {

    // Usar un límite pequeño para que la demostración sea viable
    private static final int MAXIMO = 100;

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

    static void probar(String nombre, String contenido){
        try(
                StringReader entrada = new StringReader(contenido)
                ) {
            String mensaje = leer(entrada);

            if (mensaje == null){
                System.out.println(nombre + ": cierre sin mensaje");
            }else {
                System.out.println(
                        nombre + ": mensaje = [" + mensaje + "]"
                );
            }
        }catch (IOException e) {
            System.out.println(nombre + ": ERROR " + e.getMessage());
        }

    }

    public static void main(String[] args) {
        probar("LF", "Hola\n");
        probar("CRLF", "Hola\r\n");
        probar("Línea vacía", "\n");
        probar("Cierre limpio", "");
        probar("Incompleto", "Hola");
        probar("CR incorrecto", "Hola\rX");
        probar("Demasiado largo", "12345678901123456789011234567890112345678901123456789011234567890112345678901123456789011234567890112345678901\n");
    }
}
// Aquí utilizamos StringReader para probar el lector como texto en memoria. Cuando lo conectemos al socket, el método seguirá recibiendo un Reader.
// La lógica del protocolo no necesita saber si los caracteres proceden de una cadena o de una conexión.
// El límite se mide con String.length(): tecnicamente son unidades UTF-16, no bytes ni caracteres visibles. Para esta práctica utilizacremos mensajes sencillos y
// hablaremos de longitud del texto.