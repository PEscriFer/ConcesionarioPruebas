package concesionario;

/**
 * Punto de entrada: crea el concesionario y lanza los nueve clientes.
 */
public class Main {

    public static void main(String[] args) {
        String[] nombres = {"Ana", "Luis", "Marta", "Jorge", "Lucía",
                            "Pedro", "Elena", "Raúl", "Sofía"};

        Concesionario concesionario = new Concesionario();
        Cliente[] clientes = new Cliente[nombres.length];

        System.out.println("Concesionario abierto: " + Concesionario.NUM_VEHICULOS
                + " vehículos de prueba y " + nombres.length + " clientes.\n");

        long inicio = System.currentTimeMillis();

        // 1. Crear y arrancar los hilos (start ejecuta run() en paralelo)
        for (int i = 0; i < nombres.length; i++) {
            clientes[i] = new Cliente(nombres[i], concesionario);
            clientes[i].start();
        }

        // 2. Esperar a que terminen todos los clientes
        for (Cliente cliente : clientes) {
            try {
                cliente.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        double segundos = (System.currentTimeMillis() - inicio) / 1000.0;
        System.out.println("\nTodos los clientes han terminado sus pruebas en "
                + String.format("%.1f", segundos) + " s.");
        System.out.println("Máximo de clientes probando a la vez: "
                + concesionario.getMaximoSimultaneo());
    }
}
