package vista;

import controlador.SoundManager;
import java.awt.CardLayout;
import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Ventana principal del juego. Usa un CardLayout para cambiar entre las tres pantallas
 * (Inicio, Instrucciones y Juego).
 */
public class JuegoMain extends JFrame {

    private static final String PANTALLA_INICIO        = "INICIO";
    private static final String PANTALLA_INSTRUCCIONES = "INSTRUCCIONES";
    private static final String PANTALLA_JUEGO         = "JUEGO";

    private final CardLayout     cardLayout;
    private final JPanel         panelPrincipal;
    private final PantallaInicio pantallaInicio;

    // Se vuelve a crear cada vez que el jugador inicia una nueva partida
    private Tablero tablero;

    public JuegoMain() {
        cardLayout     = new CardLayout();
        panelPrincipal = new JPanel(cardLayout);

        pantallaInicio = new PantallaInicio(
            e -> iniciarPartida(),
            e -> mostrarPantalla(PANTALLA_INSTRUCCIONES)
        );

        PantallaInstrucciones instrucciones = new PantallaInstrucciones(
            e -> mostrarPantalla(PANTALLA_INICIO)
        );

        panelPrincipal.add(pantallaInicio, PANTALLA_INICIO);
        panelPrincipal.add(instrucciones,  PANTALLA_INSTRUCCIONES);

        add(panelPrincipal);
        SoundManager.reproducirMusica("juego.wav");
        setTitle("Esquiva las Aves");
        setSize(800, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /**
     * Lee el nombre escrito, crea un Tablero nuevo y muestra la pantalla de juego.
     * Si quedaba un tablero de una partida anterior lo quita del panel antes.
     */
    private void iniciarPartida() {
        String nombre = pantallaInicio.getNombreJugador();

        if (tablero != null) {
            panelPrincipal.remove(tablero);
        }

        tablero = new Tablero(nombre, this);
        panelPrincipal.add(tablero, PANTALLA_JUEGO);
        mostrarPantalla(PANTALLA_JUEGO);
        tablero.requestFocusInWindow();
    }

    /**
     * Cambia la pantalla visible. Las claves válidas son INICIO, INSTRUCCIONES y JUEGO.
     */
    public void mostrarPantalla(String clave) {
        cardLayout.show(panelPrincipal, clave);
        if (clave.equals(PANTALLA_JUEGO) && tablero != null) {
            tablero.requestFocusInWindow();
        }
    }

    /**
     * Detiene el juego activo y regresa al menú principal. Lo llama el botón
     * "Volver al Inicio" desde Tablero.
     */
    public void volverAlInicio() {
        if (tablero != null) {
            tablero.detener();
        }
        mostrarPantalla(PANTALLA_INICIO);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            JuegoMain ventana = new JuegoMain();
            ventana.setVisible(true);
        });
    }
}
