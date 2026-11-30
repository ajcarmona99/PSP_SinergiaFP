import java.util.concurrent.locks.ReentrantLock;

public class Sesion6Directo {
    private static final int STOCK_INICIAL = 100_000;
    private static final int REPOSICIONES_POR_HILO = 20_000;

    private static final int VENTAS_POR_HILO = 15_000;

    static class Inventario {
        // Estado compartido
        private int stock = STOCK_INICIAL;

        // Bloqueo utilizado en el modo lock
        private final ReentrantLock bloqueo = new ReentrantLock();

        // Solo un hilo va a poder entrar al método al mismo tiempo
        synchronized void modificarSincronizado(int cambio){
            // Reposiciones y ventas adquirien el monitor del mismo inventario
            stock += cambio;
        }

        void modificarConLock(int cambio){
            // Ambas clases que son hilos utilizan ESTE MISMO BLOQUEO
            bloqueo.lock();
            try {
                stock += cambio;
            }finally {
                bloqueo.unlock();
            }
        }

        int leerTrasJoin(){
            // Solo se consulta una vez terminados todos los hilos
            return stock;
        }
    }

    // Construye la tarea que realiza cada trabajador
    static Runnable crearTarea(Inventario inventario, String modo, int repeticiones, int cambio){
        return () -> {
          for (int i = 0; i < repeticiones; i++){
              switch (modo){
                  case "synchronized":
                      inventario.modificarSincronizado(cambio);
                      break;
                  case "lock":
                      inventario.modificarConLock(cambio);
                      break;
              }
          }
        };
    }

    public static void main(String[] args) throws InterruptedException {
        // Elegimos el modo a partir de los argumentos que se le pasa al proceso
        String modo = args[0];

        // Unico inventario que es compartido
        Inventario inventario = new Inventario();

        Thread[] hilos = {
                // Cada reposicion suma una unidad
                new Thread(
                        crearTarea(
                                inventario,
                                modo,
                                REPOSICIONES_POR_HILO,
                                1
                        ), "reposicion-1"
                ),
                new Thread(
                        crearTarea(
                                inventario,
                                modo,
                                REPOSICIONES_POR_HILO,
                                1
                        ), "reposicion-2"
                ),
                // Cada venta resta una unidad
                new Thread(
                        crearTarea(
                                inventario,
                                modo,
                                VENTAS_POR_HILO,
                                -1
                        ), "venta-1"
                ),
                new Thread(
                        crearTarea(
                                inventario,
                                modo,
                                VENTAS_POR_HILO,
                                -1
                        ), "venta-2"
                )
        };

        // Arrancamos todos
        for (Thread hilo : hilos){
            hilo.start();
        }

        // Esperamos la terminacion de todos
        for (Thread hilo : hilos){
            hilo.join();
        }

        // Obtengo el resultado requerido
        int esperado = STOCK_INICIAL + 2 * REPOSICIONES_POR_HILO - 2 * VENTAS_POR_HILO;

        // Lectura de lo obtenido tras el join
        int obtenido = inventario.leerTrasJoin();

        System.out.println("Modo: " + modo);
        System.out.println("Stock esperado: " + esperado);
        System.out.println("Stock final: " + obtenido);
    }
}
