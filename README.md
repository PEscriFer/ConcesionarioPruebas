# Concesionario: pruebas de vehículos con hilos y semáforos

Trabajo de enfoque del módulo **Programación de servicios y procesos** (DAM, curso 2026-27).

Nueve clientes (hilos) quieren probar los cuatro vehículos de exposición de un concesionario,
pero solo cuatro pueden hacerlo a la vez. El acceso se controla con `java.util.concurrent.Semaphore`:

- `vehiculosLibres`: semáforo contador con 4 permisos (uno por vehículo).
- `mutex`: semáforo binario que protege la sección crítica donde se elige qué vehículo concreto se entrega.

## Clases

| Clase | Función |
|---|---|
| `Concesionario` | Recurso compartido: estado de los 4 vehículos y los dos semáforos. |
| `Cliente` | Hereda de `Thread`. Pide un vehículo, lo prueba (1-3 s) y lo devuelve. |
| `Main` | Crea el concesionario, lanza los 9 clientes con `start()` y los espera con `join()`. |

## Ejecución

Requiere Java 17 o superior. Desde IntelliJ IDEA o NetBeans: abrir la carpeta como proyecto Maven y ejecutar `concesionario.Main`.

Desde la terminal:

```
javac -encoding UTF-8 -d out src/main/java/concesionario/*.java
java -Dstdout.encoding=UTF-8 -cp out concesionario.Main
```

## Ejemplo de salida

```
Ana ... probando vehículo ... 1
Luis ... probando vehículo ... 2
Marta ... probando vehículo ... 3
Jorge ... probando vehículo ... 4
Jorge ... terminó de probar el vehículo ... 4
Lucía ... probando vehículo ... 4
...
Máximo de clientes probando a la vez: 4
```

Autor: Pablo Escribano Fernández
