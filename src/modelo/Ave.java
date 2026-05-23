package modelo;

import java.util.List;
import java.util.Random;

/**
 * Ave enemiga que cae verticalmente por uno de los tres carriles.
 * Cada instancia tiene su propio carril y su propia velocidad.
 */
public class Ave extends Sprite {

    private int velocidad;
    private int carril;            // 0, 1 o 2
    private int[] xCarriles;       // posiciones X de cada carril
    private int altoPantalla;
    private static final Random generador = new Random();

    /**
     * Crea un ave en el carril indicado con una velocidad aleatoria entre el mínimo
     * y el máximo recibidos.
     */
    public Ave(int carril, int[] xCarriles, int altoPantalla,
               int velocidadMin, int velocidadMax) {
        super(0, 0);
        this.carril = carril;
        this.xCarriles = xCarriles;
        this.altoPantalla = altoPantalla;
        cargarImagen("ave.png", 80);   // 80 px de ancho

        // Posición inicial por defecto, luego se reposicionará con la lista
        x = xCarriles[carril] - (ancho == 0 ? 80 : ancho) / 2;
        y = -generador.nextInt(300) - 50;
        velocidad = generador.nextInt(velocidadMax - velocidadMin + 1) + velocidadMin;
    }

    /**
     * Baja el ave un paso. Devuelve true si ya salió por la parte de abajo.
     */
    public boolean caer() {
        y += velocidad;
        return y > altoPantalla;
    }

    /**
     * Reposiciona el ave arriba de la pantalla con una nueva velocidad aleatoria.
     * Garantiza que siempre quede al menos un carril libre para que el jugador no muera
     * sin opción.
     */
    public void reposicionar(int velocidadMin, int velocidadMax, List<Ave> todasAves) {
        velocidad = generador.nextInt(velocidadMax - velocidadMin + 1) + velocidadMin;
        if (ancho == 0) ancho = 80;
        x = xCarriles[carril] - ancho / 2;

        boolean posicionValida = false;
        int intentos = 0;

        while (!posicionValida && intentos < 100) {
            y = -generador.nextInt(800) - 100;
            posicionValida = true;

            int avesEnMismaFila = 0;

            if (todasAves != null) {
                for (Ave otra : todasAves) {
                    if (otra != this && otra.getY() < altoPantalla) {
                        int distY = Math.abs(otra.getY() - this.y);

                        // REGLA 1: Evitar el "staggering" imposible.
                        // O están en la misma fila (distY <= 40) o están muy separadas (distY >= 280)
                        if (distY > 40 && distY < 280) {
                            posicionValida = false;
                            break;
                        }

                        // REGLA 2: Contar cuántas aves hay en la misma fila
                        if (distY <= 40) {
                            avesEnMismaFila++;
                        }
                    }
                }
            }

            // REGLA 3: Máximo 2 aves por fila para siempre dejar 1 carril libre
            if (avesEnMismaFila >= 2) {
                posicionValida = false;
            }

            intentos++;
        }

        // Failsafe por si el ciclo no encuentra hueco (muy raro con solo 3 aves)
        if (!posicionValida) {
            y = -1500 - generador.nextInt(500);
        }
    }

    public int getCarril() { return carril; }
    public int getVelocidad() { return velocidad; }
}
