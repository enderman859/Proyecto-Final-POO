package modelo;

import java.util.Random;

/**
 * Bonificación que cae por un carril aleatorio. Puede ser una vida extra o un escudo
 * de invencibilidad temporal. Hereda de Sprite para reutilizar la posición y la imagen.
 */
public class PowerUp extends Sprite {

    public static final int TIPO_VIDA = 0;
    public static final int TIPO_ESCUDO = 1;

    private static final Random generador = new Random();

    private int tipo;
    private final int[] xCarriles;
    private final int altoPantalla;
    private int velocidad;
    private boolean activo;

    public PowerUp(int[] xCarriles, int altoPantalla) {
        super(0, -100);
        this.xCarriles    = xCarriles;
        this.altoPantalla = altoPantalla;
        this.activo       = false;
        this.tipo         = TIPO_VIDA; // por defecto
        cargarImagen("vida.png", 40);
    }

    /**
     * Coloca el power-up en un carril aleatorio fuera de la pantalla y lo activa.
     * Cada vez que se activa se sortea de nuevo si será vida o escudo.
     */
    public void activar() {
        int carril = generador.nextInt(3);
        x          = xCarriles[carril] - ancho / 2;
        y          = -50;
        velocidad  = 3;
        activo     = true;

        // Seleccionamos al azar el tipo de power-up
        tipo = generador.nextInt(2);
        if (tipo == TIPO_VIDA) {
            cargarImagen("vida.png", 40);
        } else {
            cargarImagen("escudo.png", 40);
        }
    }

    public int getTipo() {
        return tipo;
    }

    /**
     * Baja el power-up un paso. Si ya salió de la pantalla lo desactiva.
     *
     * @return true si salió de la pantalla sin que el jugador lo recogiera
     */
    public boolean caer() {
        if (!activo) return false;
        y += velocidad;
        if (y > altoPantalla) {
            activo = false;
            y      = -100;
            return true;
        }
        return false;
    }

    /** Lo desactiva porque el avión lo recogió. Lo manda fuera para que no colisione de nuevo. */
    public void recoger() {
        activo = false;
        y      = -100;
    }

    public boolean isActivo() {
        return activo;
    }
}
