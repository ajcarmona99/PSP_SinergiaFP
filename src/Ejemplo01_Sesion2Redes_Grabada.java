import java.util.Locale;

// Primero vamos a escribir un método que recibe un String y devulve otro String.
// En este caso, no se necesita sockets. Su responsabilidad es interpretar una petición.
// Después lo conectamos al servidor.
// SUMA 2 3 -> procesar -> OK 5
public class Ejemplo01_Sesion2Redes_Grabada {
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

    public static void main(String[] args) {
        // Probamos el protocolo sin abrir ninguna conexión
        String[] peticiones = {
                "SUMA 2 3",
                "SUMA -4 10",
                "SUMA hola 3",
                "SUMA 1 2 3",
                "MAYUS hola psp",
                "DESCONOCIDO",
                "FIN"
        };

        for (String peticion : peticiones){
            System.out.println(
                    peticion + " => " + procesar(peticion)
            );
        }
    }
}
// En el split el número dos indica el máximo de partes.
// Para MAYUS hola mundo, obtenemos primero MAYUS y hola mundo. Asi conservamos toda la frase en el segundo elemento.
// Convertirmos en un antero antes de sumar, los dos operandos deben caben en un int, pero su suma podría no caber.
// Convertimos el primero a long antes de sumar. La operación entonces se utiliza con long.