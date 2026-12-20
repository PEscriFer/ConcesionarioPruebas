package concesionario;

import java.util.concurrent.Semaphore;

/**
 * Recurso compartido del programa: los cuatro vehículos de exposición.
 *
 * Usa dos semáforos:
 *  - vehiculosLibres: semáforo contador con 4 permisos. Limita a cuatro
 *    el número de clientes (hilos) que pueden estar probando a la vez.
 *  - mutex: semáforo binario (1 permiso). Protege la sección crítica en la
 *    que se consulta y modifica qué vehículo concreto está ocupado.
 */
public class Concesionario {

    /** Número de vehículos de exposición disponibles. */
    public static final int NUM_VEHICULOS = 4;

    /** Semáforo contador. fair = true: los clientes entran por orden de llegada (evita la inanición). */
    private final Semaphore vehiculosLibres = new Semaphore(NUM_VEHICULOS, true);

    /** Semáforo binario que protege el array de vehículos y los contadores. */
    private final Semaphore mutex = new Semaphore(1);

    /** ocupado[i] == true significa que el vehículo i + 1 lo está probando un cliente. */
    private final boolean[] ocupado = new boolean[NUM_VEHICULOS];

    /** Datos para depurar: clientes probando ahora mismo y máximo alcanzado. */
    private int clientesProbando = 0;
    private int maximoSimultaneo = 0;

    /**
     * El cliente pide un vehículo. Si los cuatro están ocupados, el hilo se
     * bloquea en acquire() hasta que otro cliente devuelva uno.
     *
     * @return número del vehículo asignado (de 1 a 4)
     * @throws InterruptedException si el hilo es interrumpido mientras espera
     */
    public int cogerVehiculo() throws InterruptedException {
        vehiculosLibres.acquire();          // espera si los 4 coches están ocupados

        mutex.acquireUninterruptibly();     // entrada a la sección crítica
        try {
            for (int i = 0; i < NUM_VEHICULOS; i++) {
                if (!ocupado[i]) {
                    ocupado[i] = true;
                    clientesProbando++;                 // contadores para depurar
                    maximoSimultaneo = Math.max(maximoSimultaneo, clientesProbando);
                    return i + 1;
                }
            }
            // Nunca debería llegar aquí: el semáforo contador garantiza que hay uno libre.
            throw new IllegalStateException("Ningún vehículo libre");
        } finally {
            mutex.release();                // salida de la sección crítica
        }
    }

    /**
     * El cliente devuelve el vehículo que estaba probando y deja paso al
     * siguiente cliente que esté esperando.
     *
     * @param numeroVehiculo número del vehículo (de 1 a 4)
     */
    public void devolverVehiculo(int numeroVehiculo) {
        mutex.acquireUninterruptibly();
        try {
            ocupado[numeroVehiculo - 1] = false;
            clientesProbando--;
        } finally {
            mutex.release();
        }
        vehiculosLibres.release();          // suma un permiso y despierta a un cliente en espera
    }

    /** @return el mayor número de clientes que han probado vehículos a la vez */
    public int getMaximoSimultaneo() {
        mutex.acquireUninterruptibly();
        try {
            return maximoSimultaneo;
        } finally {
            mutex.release();
        }
    }
}
