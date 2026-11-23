// Técnica A : tiene el microscopio -> pide la camara
// Tecnica B: tiene la caámara -> pide el microscopio
//
// Queremos que todos pidan primero el microspotio y luego la camara. Si B espera al microscopio, todavía no tiene la cámara.
// El hilo A puede cogerla, trabajar y liberar a ambos.

// ¿Basta con cambiar el orden de B y dejar ambosListos.await?
// No. A tendría el microscopio y esperaría en el punto de punto de encuentro; el hilo B no llegaría a ese punto porque necesitaría el microscopio.
// Si echamos marcha atras al commit de "Espera ciruclar" el plazo terminaria esa espera, pero el protocolo seguiría mal diseñado.

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

// Cada persona tiene algo que la otra lo necesita. Si ambas esperan de manera indefinida
// sin soltar lo que tienen, aparece una espera circular. Vamos a reproducir ese patron sin dejar la JVM colgada
public class LaboratorioSesion6Multihilo_Grabada {
    // Simplemente en esta version vamos a tener un candado que es el primero y otro candado que representa el bloqueo del segundo
    static void usar(ReentrantLock primero, ReentrantLock segundo){
        // Adquirimos el candado del primero
        primero.lock();

        // Se intenta adquirir el candado del segundo
        try {
            segundo.lock();
            try {
                System.out.println(Thread.currentThread().getName() + " trabaja con ambos recursos.");
            }finally {
                segundo.unlock();
            }
        }finally {
            // RECORDAR SIEMPRE LOS DESBLOQUEOS DE LOS CANDADOS TIENEN QUE APARECER EN EL INTERIOR DE LOS BLOQUES FINALLY
            primero.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Creo el ejemplo que he mencionado anteriormente al inicio del ejercicio
        ReentrantLock microscopio = new ReentrantLock();
        ReentrantLock camara = new ReentrantLock();

        Thread a = new Thread(() -> usar(microscopio, camara), "Técnica A");
        Thread b = new Thread(() -> usar(microscopio, camara), "Técnica B");

        // Inicializamos todas las ténicas y posteriormente esperamos que terminen
        a.start();
        b.start();
        a.join();
        b.join();

        // Ponemos un mensaje de cierre de la aplicacion
        System.out.println("El laborario ha cerrado");
    }
}

// Ahora tenemos que los dos hilos trabajan con ambos recursos, uno después del otro, y el programa termina. Puede empezar cualquiera de los hilos.
//
// Antes usábamos un plazo para salir si los recursos quedaban atrapados. Ahora evitamos el ciclo con una regla: todos adquieren estos recursos en el mismo orden.
// Esta regla tiene que cumplirse en todos los lugamos que toman ambos candados.

