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