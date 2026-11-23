// Tenemos una sola unidad en un almacén. Dos vendedores intentan verderla a la vez.
// Cada vendedor tiene que comprobar si queda alguna, y si queda descontarla.
// ¿Qué puede pasar si dos acciones se intercalan?

// VENDEDOR A: Comprueba -> queda 1
// VENDEDOR B: Comprueba -> queda 1
// VENDEDOR A: vende
// VENDEDOR B: vende

// ¿Serviria solo proteger el descuento?
// Habría que proteger tanto la comprobación como el descuento junto. Si ambos ya comprobaron que había stock, proteger solo el descuento llegas tarde.

import java.util.concurrent.locks.ReentrantLock;

// ReentrantLock es un candado que podemos adquirir y liberar explicitamente. Los vendedores usan el mismo candado. Cada uno entra, comprueba y actualiza y sale antes de
// entre otro.
public class AlmacenSesion6Multihilo_Grabada {
    // Creamos la variable que me hace de candando
    private final ReentrantLock candado = new ReentrantLock();

    // Como en este ejercicio queremos ver como dos hilos se organizan para vender la misma unidad
    private int unidades = 1;

    void vender(){

        // Para identificar al vendedor que esta gestionando la venta
        // pues tomamos el nombre del hilo que está realizando la ejecucion
        String vendedor = Thread.currentThread().getName();

        // Tomamos un string un resultado que va a decir unicamente si la venta ha sido realizada o esta sin stock
        String resultado;

        // Una vez que el hilo entra hacemos que el candado se adquiera
        candado.lock();

        try {
            if (unidades > 0){
                unidades --;
                resultado = "venta realizada";
            } else {
                resultado = "sin stock";
            }
        }finally {
            candado.unlock();
        }

        System.out.println(vendedor + ": " + resultado);
    }

    public static void main(String[] args) throws InterruptedException {
        // Vamos a simular que dos vendedores estan intentando entrar a realizar la venta
        AlmacenSesion6Multihilo_Grabada almacen = new AlmacenSesion6Multihilo_Grabada();

        // Tenemos aquí los dos vendedores
        Thread a = new Thread(almacen::vender, "Vendedor A");
        Thread b = new Thread(almacen::vender, "Vendedor B");

        a.start();
        b.start();
        a.join();
        b.join();

        System.out.println("Unidades finales: " + almacen.unidades);
    }
}

// almacen::vender significa que el hilo ejeecutará vender() sobre ese objeto. Equivale a () -> almacen.vender().
// unlock() va en finally para liberar el candado aunque el fallo el trabajo. La adquisión de l candado se realiza antes del try.
// El println queda fuera del candado: ya tenemos el resultado y no necesitamos seguir bloqueando a otro vendedor mientras imprimimos.
