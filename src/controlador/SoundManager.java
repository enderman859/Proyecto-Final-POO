package controlador;

import javax.sound.sampled.*;
import java.net.URL;

/**
 * Reproduce los efectos de sonido y la música de fondo del juego.
 * Los archivos .wav deben estar en /resources/sounds/.
 */
public class SoundManager {

    // Clip que se mantiene corriendo para la música de fondo (loop continuo)
    private static Clip clipMusica;

    /**
     * Reproduce un efecto de sonido una sola vez. Se usa un hilo aparte para no
     * bloquear el hilo de eventos de Swing mientras se carga el archivo.
     */
    public static void reproducirSonido(String nombreArchivo) {
        new Thread(() -> {
            try {
                URL url = SoundManager.class.getResource("/resources/sounds/" + nombreArchivo);
                if (url == null) return;
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            } catch (Exception e) {
                // No interrumpir el juego si falta el archivo de sonido
            }
        }).start();
    }

    /**
     * Pone música de fondo en loop. Si ya había otra música corriendo la detiene primero.
     */
    public static void reproducirMusica(String nombreArchivo) {
        detenerMusica();
        new Thread(() -> {
            try {
                URL url = SoundManager.class.getResource("/resources/sounds/" + nombreArchivo);
                if (url == null) return;
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                clipMusica = AudioSystem.getClip();
                clipMusica.open(audioIn);
                clipMusica.loop(Clip.LOOP_CONTINUOUSLY);
                clipMusica.start();
            } catch (Exception e) {
                // Silenciar errores de audio
            }
        }).start();
    }

    /** Detiene la música de fondo si está sonando y libera el clip. */
    public static void detenerMusica() {
        if (clipMusica != null && clipMusica.isRunning()) {
            clipMusica.stop();
            clipMusica.close();
        }
        clipMusica = null;
    }
}
