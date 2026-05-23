package modelo;

import java.awt.Image;
import java.awt.Rectangle;

/**
 * Clase base de la que heredan todos los elementos visibles del juego (avión, aves, power-ups).
 * Guarda la posición, el tamaño y la imagen del objeto.
 */
public class Sprite {

    protected int x;
    protected int y;
    protected int ancho;
    protected int alto;
    protected boolean visible = true;
    protected Image imagen;

    public Sprite(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Carga la imagen desde resources/images/ a su tamaño original.
     * Si no la encuentra usa 40x30 como tamaño por defecto.
     *
     * @param nombreImagen nombre del archivo (ej. "ave.png")
     */
    protected void cargarImagen(String nombreImagen) {
        imagen = ResourceLoader.cargarImagen(nombreImagen);
        if (imagen != null) {
            ancho = ResourceLoader.getImageWidth(imagen, 40);
            alto  = ResourceLoader.getImageHeight(imagen, 30);
        } else {
            ancho = 40;
            alto  = 30;
        }
    }

    /**
     * Igual que cargarImagen pero escalando al ancho indicado y manteniendo la proporción.
     *
     * @param nombreImagen nombre del archivo
     * @param anchoDeseado ancho final en píxeles
     */
    protected void cargarImagen(String nombreImagen, int anchoDeseado) {
        Image imgOriginal = ResourceLoader.cargarImagen(nombreImagen);
        if (imgOriginal != null) {
            imagen = ResourceLoader.redimensionarImagen(imgOriginal, anchoDeseado);
            ancho = ResourceLoader.getImageWidth(imagen, anchoDeseado);
            alto  = ResourceLoader.getImageHeight(imagen, 30);
        } else {
            ancho = anchoDeseado;
            alto  = 30;
        }
    }

    /**
     * Rectángulo que se usa para detectar colisiones con otros sprites.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public Image getImagen() { return imagen; }
    public boolean isVisible() { return visible; }

    public void setVisible(boolean visible) { this.visible = visible; }
}
