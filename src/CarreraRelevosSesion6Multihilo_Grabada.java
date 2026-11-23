// El candado "aqui entra uno cada vez". La barrera dice: "podéis trabajar por separado, pero nadie pasa a la siguiente fase hasta que lleguen los tres"

// Corredor 1 : tramo 1
// Corredor 2 : tramo 1
// Corredor 3 : tramo 1

// Estos tres corredores llegan al mismo tiempo y una vez que llegan empieza el tramo 2.

import java.util.Optional;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class CarreraRelevosSesion6Multihilo_Grabada {
    // Esta tiene compo parametros al dorsal y a la barrera que nos va a hacer resolver el problema de la concurrencia
    static void  correr(int dorsal, CyclicBarrier meta){
        // Se identidica el nombre mediante el nombre del hilo que la esta ejecutando
        String nombre = Thread.currentThread().getName();
        try {
            for (int tramo = 1; tramo <= 2; tramo++){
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

// El sleep solo simula qu unos tardan más que otros. Lo que impide avanzar es await().
// Cuando llegar tercera, se ejecuta la acción que imprime TRAMO COMPLETO. La misma barrera vuelve a usarse en el segundo tramo, por eso se denomina cíclica.
// join() sirve para que main espere al equipo al final. No coordina a los corredores entre tramos.

// Aparecen tres llegadas del tramo 1, un TRAMO COMPLETO, tres llegadas del tramo 2 y otro TRAMO COMPLETO.
// El orden entre corredores de un mismo tramo puede variar. Nadie anuncia su llegada del tramo 2 antres del primer tramos completo.
