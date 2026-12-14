import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Este programa somula es un sistema de registro de incidencias informáticas en un centro educativo.
// Tenemos tres departamentos: aula, biblioteca y secretaría.
// Cada uno registra diferentes tipos de incidencias y queremos saber tanto el número total como cuántas hay de cada tipo.
public class Sesion7Directo {
    public static void main(String[] args) throws InterruptedException{
        // Variables compartidas
        AtomicInteger total = new AtomicInteger(0);
        ConcurrentHashMap<String, Integer> recuento = new ConcurrentHashMap<>(); // Aqui por cada hilo contamos el numero de incidencias que soluciona

        // Lotes de incidencias
        String[] aula = {"RED", "EQUIPO", "RED", "SOFTWARE"};
        String[] biblioteca = {"SOFTWARE", "RED", "SOFTWARE", "EQUIPO"};
        String[] secretaria = {"EQUIPO", "EQUIPO", "RED", "SOFTWARE"};

        // Creamos los tres hilos
        Thread hiloAula = new Thread(() -> {
           for (String incidencia : aula){
               // Incremento en uno el contador
               total.incrementAndGet();
               // Si encuentra una incidencia que ya corresponde suma e incrementa a un contador particular de cada una
               recuento.merge(incidencia, 1, Integer::sum);
           }
        });

        Thread hiloBiblioteca = new Thread(()-> {
           for (String incidencia : biblioteca){
               total.incrementAndGet();
               recuento.merge(incidencia, 1, Integer::sum);
           }
        });

        Thread hiloSecretaria = new Thread(() -> {
           for (String incidencia: secretaria){
               total.incrementAndGet();
               recuento.merge(incidencia, 1, Integer::sum);
           }
        });

        // Arrancamos los hilos
        hiloAula.start();
        hiloSecretaria.start();
        hiloBiblioteca.start();

        // Esperamos a que terminen todos
        hiloAula.join();
        hiloBiblioteca.join();
        hiloSecretaria.join();

        // Mostar los resultados
        System.out.println("Total de incidencias: " + total.get());
        System.out.println("RED: " + recuento.get("RED"));
        System.out.println("EQUIPO: " + recuento.get("EQUIPO"));
        System.out.println("SOFTWARE: " + recuento.get("SOFTWARE"));
    }
}
