package modelo;

import java.awt.Image;
import javax.swing.ImageIcon;
import java.net.URL;

/**
 * Utilidad para cargar imágenes de la carpeta resources/images/.
 * Todos los métodos son estáticos, no se instancia.
 */
public class ResourceLoader {

    /**
     * Carga una imagen por su nombre de archivo. Para avion.png y ave.png se
     * aplica transparencia al color del fondo para que no se vea el recuadro blanco.
     */
    public static Image cargarImagen(String nombreImagen) {
        try {
            URL url = ResourceLoader.class.getResource("/resources/images/" + nombreImagen);
            if (url == null) {
                return null;
            }
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(url);

            // Hacer el fondo transparente para los sprites (asumiendo que el pixel 0,0 es fondo)
            if (nombreImagen.equals("avion.png") || nombreImagen.equals("ave.png")) {
                return makeColorTransparent(img);
            }
            return img;
        } catch (Exception e) {
            return null;
        }
    }

    private static Image makeColorTransparent(java.awt.image.BufferedImage im) {
        int bgColor = im.getRGB(0, 0); // Tomar el color de la esquina superior izquierda

        java.awt.image.ImageFilter filter = new java.awt.image.RGBImageFilter() {
            public int markerRGB = bgColor | 0xFF000000;
            public final int filterRGB(int x, int y, int rgb) {
                int r1 = (rgb >> 16) & 0xFF;
                int g1 = (rgb >> 8) & 0xFF;
                int b1 = rgb & 0xFF;
                int r2 = (markerRGB >> 16) & 0xFF;
                int g2 = (markerRGB >> 8) & 0xFF;
                int b2 = markerRGB & 0xFF;

                // Tolerancia para eliminar colores parecidos al fondo
                if (Math.abs(r1-r2) < 30 && Math.abs(g1-g2) < 30 && Math.abs(b1-b2) < 30) {
                    return 0x00FFFFFF & rgb; // Transparente
                }
                return rgb;
            }
        };
        java.awt.image.ImageProducer ip = new java.awt.image.FilteredImageSource(im.getSource(), filter);
        return java.awt.Toolkit.getDefaultToolkit().createImage(ip);
    }

    /**
     * Escala la imagen al ancho indicado conservando la proporción.
     */
    public static Image redimensionarImagen(Image original, int anchoDeseado) {
        if (original == null) return null;
        int anchoOrig = original.getWidth(null);
        int altoOrig  = original.getHeight(null);
        if (anchoOrig <= 0 || altoOrig <= 0) return original;
        int altoDeseado = (int) ((double) altoOrig / anchoOrig * anchoDeseado);
        return original.getScaledInstance(anchoDeseado, altoDeseado, Image.SCALE_SMOOTH);
    }

    public static int getImageWidth(Image img, int defecto) {
        if (img == null) return defecto;
        int w = img.getWidth(null);
        return (w > 0) ? w : defecto;
    }

    public static int getImageHeight(Image img, int defecto) {
        if (img == null) return defecto;
        int h = img.getHeight(null);
        return (h > 0) ? h : defecto;
    }
}
