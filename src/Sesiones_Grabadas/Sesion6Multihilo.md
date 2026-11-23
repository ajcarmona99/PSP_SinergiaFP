# Candados, interbloqueos y barreras en Java

1) Proteger una venta con ReentrantLock
2) Dos recursos pedidos en orden contrario
3) Corregir el labotario: mismo orden para todos.
4) Coordinar fases con CyclicBarrier.

Archivo 1 -> Almacen -> ¿como evitamos que dos hilos se lleven la última unidad
del almacén.

Archivo 2 -> Laboratorio -> ¿qué pasa si dos hilos necesitan los mismo recuersos,
pero los piden en orden contrario?

Archivo 3 -> CarreraRelevos -> ¿cómo hacemos que un quipo entero termine una fase
antes de empezar la siguiente?

## Recapitulación

Hoy hemos protegido un dato, evitando una espera circular y coordinando un cambio de fase.

Siempre para elegir una herramienta, preguntaros qué regla necesita cumplir el programa.

# Ejercicio para casa

Quiero un programa parecido a CarreraRelevo pero esta con cuatro corredores y tres tramos. Debe funcionar
en modo norma, y si el programa se ejecuta con el argumento retirada, el corredor 3 debe retirarse antes
del ercer tramo.