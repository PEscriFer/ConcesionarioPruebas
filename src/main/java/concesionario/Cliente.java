package concesionario;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Cada cliente es un hilo independiente que quiere probar un vehículo.
 * Hereda de Thread y sobrescribe run() con lo que hace el cliente.
 */
public class Cliente extends Thread {

    /** Duración mínima y máxima de una prueba, en milisegundos. */
    private static final int PRUEBA_MIN_MS = 1000;
    private static final int PRUEBA_MAX_MS = 3000;

    private final Concesionario concesionario;

    public Cliente(String nombre, Concesionario concesionario) {
        super(nombre);                       // el nombre del hilo es el nombre del cliente
        this.concesionario = concesionario;
    }

    @Override
    public void run() {
        int vehiculo = 0;                               // 0 = aún no tiene vehículo
        try {
            vehiculo = concesionario.cogerVehiculo();   // puede quedarse esperando aquí
            System.out.println(getName() + " ... probando vehículo ... " + vehiculo);

            // Simula el tiempo que dura la prueba (entre 1 y 3 segundos)
            Thread.sleep(ThreadLocalRandom.current().nextInt(PRUEBA_MIN_MS, PRUEBA_MAX_MS + 1));

            System.out.println(getName() + " ... terminó de probar el vehículo ... " + vehiculo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // Se devuelve el vehículo pase lo que pase, para no dejar un permiso perdido
            if (vehiculo != 0) concesionario.devolverVehiculo(vehiculo);
        }
    }
}
