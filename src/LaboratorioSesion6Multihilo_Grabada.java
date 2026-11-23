// Técnica A : tiene el microscopio -> pide la camara
// Tecnica B: tiene la caámara -> pide el microscopio

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

// Cada persona tiene algo que la otra lo necesita. Si ambas esperan de manera indefinida
// sin soltar lo que tienen, aparece una espera circular. Vamos a reproducir ese patron sin dejar la JVM colgada
public class LaboratorioSesion6Multihilo_Grabada {
    // Como parametros tengo un candado que representa al primero, otro al segundo y una cola que representa que ambos se encuentran listo
    static void usar(ReentrantLock primero, ReentrantLock segundo, CountDownLatch ambosListos){

        // El nombre de la persona lo va a representar el hilo que se encuentra en ese momento ejecutandolo
        String nombre = Thread.currentThread().getName();

        // Adquirimos el candado del primero
        primero.lock();
        try {
            // Se notifica la persona que tiene el primer recurso
            System.out.println(nombre + " tiene su primer recurso");

            // Bajo en uno la cola que esta representando para saber que ambos recursos se van a encontrar listos
            ambosListos.countDown();

            // Jugamos con los tiempos para saber si los hilos estan podiendo acceder a los recursos o no
            if (!ambosListos.await(3, TimeUnit.SECONDS)){
                System.out.println(nombre + " :no llegó el otro hilo");
                return;
            }

            // tryLock: Si devuelve este metodo la palabra false, no ha adquirido el segundo recurso. Por so no intentamos liberarlo.
            // Si se ejecuta el finally exterior, que devuelve el primero.
            if (!segundo.tryLock(1, TimeUnit.SECONDS)){
                System.out.println(nombre + ": tiempo agotado; libera su recurso");
                return;
            }

            try {
                System.out.println(nombre + " trabaja con ambos recursos");
            }finally {
                segundo.unlock();
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }finally {
            // Para la liberacion del recurso del candado siempre ponerlo en el finally
            primero.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Creo el ejemplo que he mencionado anteriormente al inicio del ejercicio
        ReentrantLock microscopio = new ReentrantLock();
        ReentrantLock camara = new ReentrantLock();

        // El contador empieza en dos. Cada hilo lo baja cuando ya tiene su primer recurso.
        // Así sabemos que ambos han llegado a ese punto antes de empezar al pedir el segundo.
        // El contador organizar la demostracion: porque realmente no libera ningun recurso.
        CountDownLatch ambosListos = new CountDownLatch(2);

        Thread a = new Thread(() -> usar(microscopio, camara, ambosListos), "Técnica A");
        Thread b = new Thread(() -> usar(microscopio, camara, ambosListos), "Técnica B");

        // Inicializamos todas las ténicas y posteriormente esperamos que terminen
        a.start();
        b.start();
        a.join();
        b.join();

        // Ponemos un mensaje de cierre de la aplicacion
        System.out.println("El laborario ha cerrado");
    }
}

// En la ejecucion normal vemos que ambos siempre adquieren su primer recurso y al menos udo de eelos agota la espera del segundo.
// El otro puede llegar a adquirir ambos recursos cuando el primero libera el suyo, o también agota su espera. No hay un prden exacto de salida.
//
// ¿Hemos dectetado que haya un interbloqueo permante?
// No. Hemos hecho con este ejemplo es reproducir la espera circular que podría dejar a los hilos colgados si la espera fuera indefinida.
// Aquí el plazo permite salir. Un timeout por sí solo demuestra un interbloqueo: también puede ocurrir si un recurso tarda en quedar libre.

