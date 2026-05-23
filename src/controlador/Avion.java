package controlador;

import java.awt.event.KeyEvent;
import modelo.Sprite;

/**
 * Avión que controla el jugador. Se mueve entre los tres carriles de forma instantánea
 * con las flechas izquierda y derecha. Hereda de Sprite la imagen, la posición y la caja
 * de colisiones.
 */
public class Avion extends Sprite {

    // 0 = izquierda, 1 = centro, 2 = derecha
    private int carrilActual = 1;
    private final int[] xCarriles;

    /**
     * Crea el avión en el carril central, a la altura indicada.
     *
     * @param y         posición vertical del avión
     * @param xCarriles coordenadas X del centro de cada carril
     */
    public Avion(int y, int[] xCarriles) {
        super(0, y);
        this.xCarriles = xCarriles;
        cargarImagen("avion.png", 100);   // 100 px de ancho para que se vea mas grande
        actualizarPosicion();
    }

    // Centra el avión dentro del carril actual
    private void actualizarPosicion() {
        if (ancho == 0) ancho = 100;
        x = xCarriles[carrilActual] - ancho / 2;
    }

    /** Llamado en cada tick del timer principal del juego. */
    public void mover() {
        actualizarPosicion();
    }

    /**
     * Mueve el avión al carril izquierdo o derecho según la tecla pulsada.
     * El salto es instantáneo, no hay transición.
     */
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT && carrilActual > 0) {
            carrilActual--;
        }
        if (key == KeyEvent.VK_RIGHT && carrilActual < 2) {
            carrilActual++;
        }
        actualizarPosicion();
    }

    public void keyReleased(KeyEvent e) {
        // Movimiento discreto: no se necesita accion al soltar la tecla
    }

    public int getCentroX() {
        return x + ancho / 2;
    }
}
