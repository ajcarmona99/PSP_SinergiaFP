// RETO: ¿que pasa si falta un corredor?
// El corredor 3 se retira antes de llegar al tramo 2.
// Quiero que el tramo 1 se complete y que el programa termine aunque el tramo 2 no pueda completarse.

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class CarreraRelevosRetoFinalSesion6Multihilo_Grabada {
    // Esta tiene compo parametros al dorsal y a la barrera que nos va a hacer resolver el problema de la concurrencia
    static void  correr(int dorsal, CyclicBarrier meta){
        // Se identidica el nombre mediante el nombre del hilo que la esta ejecutando
        String nombre = Thread.currentThread().getName();
        try {
            for (int tramo = 1; tramo <= 2; tramo++){
                if (dorsal == 3 && tramo == 2){
                    System.out.println(nombre + " se retira antes del tramo 2");
                    return;
                }
                // Duermo el hilo que entra
                Thread.sleep(200L * dorsal);
                System.out.println(nombre + " llega del tramo " + tramo);

                // Obtengo el recurso de la barrera
                meta.await(3, TimeUnit.SECONDS);
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }catch (TimeoutException e){
            System.out.println(nombre + ":agotó el tiempo de espera");
        }catch (BrokenBarrierException e){
            System.out.println(nombre + ": la barrera se ha roto.");
        }
    }
    public static void main(String[] args) throws InterruptedException {
        // Lo que representa una barrera es el CyclicBarrier
        // Se inicializa en tres porque tenemos un total de tres tramos
        CyclicBarrier meta = new CyclicBarrier(3, () -> System.out.println("--- TRAMO COMPLETO ---"));

        // Inicializamos tantos hilos como corredores tengamos
        Thread[] equipo = new Thread[3];

        // Creo todos los hilos que son los equipos y posteriormente los inicializo
        for (int i = 0; i < equipo.length; i++){
            int dorsal = i + 1;
            equipo[i] = new Thread(() -> correr(dorsal, meta), "Corredor " + dorsal);
            equipo[i].start();
        }

        // Una vez que se ha inicializados los corredores pues esperamos que termine
        for (Thread corredor : equipo){
            corredor.join();
        }

        System.out.println("Fin de la prueba");
    }
}
// El tramo 1 se completa. En el tramo 2, un corredor agota la espera y rompe la barrera.
// Al romper la barrera, se recibe la excepcion de BrokenBarrierExcepcion. No aparece un segundo TRAMO COMPLETO y el progama termina.

// ¿Cambiamos la barreara a dos participantes seria una buena solución?
// No para este requisito: permitiría cerrar una fase con dos corredores aunque el equipo inicial fuese de tres.
// Estariamos cambiando la regla del ejercicio pero no gestionando la retirada.
