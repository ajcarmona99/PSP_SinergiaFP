import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

public class Sesion5Directo {
    // Agrupar el resultado de cada trabajador
    // Dos metodos: uno que es suma() y otro que es superioresA25()
    record Resultado(long suma, int superioresA25){}

    // Analiza un intervalo del array, y nuestro desde esta incluido y nuestro hasta no lo esta
    static Resultado analizar(int[] temperaturas, int desde, int hasta, boolean provocarFallo, CountDownLatch iniciados) throws InterruptedException {

        // Avisamos de este trabajador ha entrado en el método
        // Esto no significa que vaya a terminar el metodo correctamente
        iniciados.countDown();

        // Si detectamos una interrupción solicitada
        if(Thread.currentThread().isInterrupted()){
            throw new InterruptedException("Trabajador interrumpido al comenzar.");
        }

        // Simulamos un error cuando corresponde
        if (provocarFallo){
            throw new IllegalArgumentException("Fallo simulado en el segundo trabajador");
        }

        // Cada trabajador mantiene su propio suma local
        long suma = 0;

        // Cada trabajador mantiene su propio contador
        int superioresA25 = 0;

        // Recorremos únicamnete el tramo asignado
        for (int posicion = desde; posicion < hasta; posicion++){

            // Si tengo una interrupcion lanzo una excepcion
            if(Thread.currentThread().isInterrupted()){
                throw new InterruptedException("Análisis interrumpido.");
            }

            // Leemos una temperatura del array
            int temperatura = temperaturas[posicion];

            // Añadimos el acumulador local
            suma += temperatura;

            // Contamos solamente las estrictamente superiores a 25
            if (temperatura > 25){
                superioresA25++;
            }
        }

        // Devolvemos los dos resultados en este tramo
        return new Resultado(suma, superioresA25);
    }

    public static void main(String[] args) {

        // Array compartido para la lectura de las temperaturas
        int[] temperaturas = {18, 21, 18, 25, 30, 28, 17, 22, 26, 24, 20, 29};

        // Activar el fallo si recibimos el argumento "error"
        boolean provocarFallo = args.length > 0 && args[0].equalsIgnoreCase("error");

        // Calculamos el punto de separación de los intervalos
        int mitad = temperaturas.length / 2;

        // Esperamos una señal de cada trabajador
        CountDownLatch iniciados = new CountDownLatch(2);

        // Primera tarea
        FutureTask<Resultado> primera = new FutureTask<>(() -> analizar(temperaturas, 0, mitad, provocarFallo, iniciados));

        // Segunda tarea
        FutureTask<Resultado> segunda = new FutureTask<>(() -> analizar(temperaturas, mitad, temperaturas.length, provocarFallo, iniciados));

        // Creamos los hilos y lo inicializo
        Thread hiloA = new Thread(primera, "temperaturas-1");
        Thread hiloB = new Thread(segunda, "temperaturas-2");
        hiloA.start();
        hiloB.start();

        try {
            // Esperamos a que ambos trabajadores se hayan inicializado
            iniciados.await();

            Resultado resultadoA = primera.get();
            Resultado resultadoB = segunda.get();

            System.out.println("HiloA");
            System.out.println("Suma: " + resultadoA.suma());
            System.out.println("Mayores de 25: " + resultadoA.superioresA25());

            System.out.println("HiloB");
            System.out.println("Suma: " + resultadoB.suma());
            System.out.println("Mayores de 25: " + resultadoB.superioresA25());
        }catch (Exception e){
            System.out.println("Ha ocurrido un fallo");
        }
    }
}
