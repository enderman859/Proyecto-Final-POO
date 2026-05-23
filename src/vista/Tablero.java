package vista;

import controlador.Avion;
import controlador.Historial;
import controlador.SoundManager;
import modelo.Ave;
import modelo.Jugador;
import modelo.PowerUp;
import modelo.ResourceLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * Panel principal del juego. Aquí está el bucle de juego (con un Timer),
 * la lógica de colisiones, el ciclo de día y noche, el manejo de power-ups
 * y el pintado de todos los elementos en pantalla.
 */
public class Tablero extends JPanel implements ActionListener {

    // ---------- Dimensiones de pantalla ----------
    private static final int ANCHO = 800;
    private static final int ALTO  = 600;

    // ---------- Carriles ----------
    private final int[] xCarriles = { ANCHO / 6, ANCHO / 2, (5 * ANCHO) / 6 };
    private int offsetDash = 0;

    // ---------- Referencia al frame padre (para navegacion) ----------
    private final JuegoMain ventanaPadre;

    // ---------- Datos del jugador ----------
    private final String nombreJugador;

    // ---------- Timers ----------
    private Timer timer;
    private Timer timerReloj;
    private Timer timerDificultad;
    private Timer timerPuntaje;
    private Timer timerPowerUp;

    // ---------- Entidades del juego ----------
    private Avion         avion;
    private ArrayList<Ave> aves;
    private PowerUp       powerUp;
    private Image         imgFondo;

    // ---------- Estado del juego ----------
    private int     vidas          = 3;
    private int     puntaje        = 0;
    private int     tiempoSegundos = 0;
    private boolean enJuego        = true;
    private boolean esDeNoche      = false;
    private float   oscurecimiento = 0f;

    // ---------- Dificultad progresiva ----------
    private int velocidadMin = 4;
    private int velocidadMax = 4;
    private int nivel        = 1;

    // ---------- Animaciones y Poderes ----------
    private int tickAnimacion = 0;
    private int tiempoPoder   = 0;

    // ---------- Boton visible en la pantalla de Game Over ----------
    private JButton btnVolver;

    /**
     * Crea el tablero para una nueva partida.
     *
     * @param nombreJugador nombre escrito en la pantalla de inicio
     * @param ventanaPadre  referencia al JFrame principal, para poder regresar al inicio
     */
    public Tablero(String nombreJugador, JuegoMain ventanaPadre) {
        this.nombreJugador = nombreJugador;
        this.ventanaPadre  = ventanaPadre;
        setLayout(null);
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setFocusable(true);
        addKeyListener(new TAdapter());
        crearBotonVolver();
        iniciarJuego();
    }

    // Botón "Volver al Inicio" que sale al terminar la partida. Arranca oculto.
    private void crearBotonVolver() {
        btnVolver = new JButton("Volver al Inicio");
        btnVolver.setFont(new Font("Arial", Font.BOLD, 14));
        btnVolver.setBackground(new Color(70, 70, 70));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setBorderPainted(false);
        btnVolver.setBounds(ANCHO / 2 - 100, 440, 200, 38);
        btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVolver.setVisible(false);
        btnVolver.addActionListener(e -> ventanaPadre.volverAlInicio());
        add(btnVolver);
    }

    /**
     * Reinicia el estado del juego y arranca los timers. Se llama al crear el tablero
     * y también si se reutiliza para una partida nueva.
     */
    private void iniciarJuego() {
        vidas          = 3;
        puntaje        = 0;
        tiempoSegundos = 0;
        velocidadMin   = 4;
        velocidadMax   = 4;
        nivel          = 1;
        esDeNoche      = false;
        oscurecimiento = 0f;
        enJuego        = true;
        tiempoPoder    = 0;
        btnVolver.setVisible(false);

        crearEntidades();
        iniciarTimers();
        SoundManager.reproducirMusica("juego.wav");
    }

    // Crea el avión, las 3 aves y el power-up. También carga el fondo.
    private void crearEntidades() {
        avion   = new Avion(ALTO - 150, xCarriles);
        aves    = new ArrayList<>();
        powerUp = new PowerUp(xCarriles, ALTO);
        imgFondo = ResourceLoader.cargarImagen("fondo.png");

        for (int c = 0; c < 3; c++) {
            aves.add(new Ave(c, xCarriles, ALTO, velocidadMin, velocidadMax));
        }
        for (Ave a : aves) {
            a.reposicionar(velocidadMin, velocidadMax, aves);
        }
    }

    // Arranca los 5 timers: bucle principal, reloj, dificultad, puntaje y power-ups
    private void iniciarTimers() {
        detenerTimers();

        timer           = new Timer(15, this);
        timerReloj      = new Timer(1000, e -> tiempoSegundos++);
        timerDificultad = new Timer(10000, e -> aumentarDificultad());
        timerPuntaje    = new Timer(1000, e -> { if (enJuego) puntaje += 10; });
        timerPowerUp    = new Timer(15000, e -> {
            if (enJuego && !powerUp.isActivo()) powerUp.activar();
        });

        timer.start();
        timerReloj.start();
        timerDificultad.start();
        timerPuntaje.start();
        timerPowerUp.start();
    }

    private void detenerTimers() {
        if (timer           != null) timer.stop();
        if (timerReloj      != null) timerReloj.stop();
        if (timerDificultad != null) timerDificultad.stop();
        if (timerPuntaje    != null) timerPuntaje.stop();
        if (timerPowerUp    != null) timerPowerUp.stop();
    }

    /**
     * Detiene timers y música. Lo llama JuegoMain cuando el jugador sale de la pantalla
     * de juego (por ejemplo al volver al inicio).
     */
    public void detener() {
        detenerTimers();
        SoundManager.detenerMusica();
    }

    // Sube el nivel y aumenta la velocidad de las aves (con tope de 15 px por tick)
    private void aumentarDificultad() {
        nivel++;
        velocidadMin = Math.min(velocidadMin + 1, 15);
        velocidadMax = velocidadMin;
    }

    // =========================================================================
    //                              PINTADO
    // =========================================================================

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarFondo(g2);
        dibujarCarriles(g2);

        if (enJuego) {
            dibujarPowerUp(g2);
            dibujarAvion(g2);
            dibujarAves(g2);
            dibujarNoche(g2);
            dibujarHUD(g2);
        } else {
            dibujarNoche(g2);
            mostrarGameOver(g2);
        }
    }

    private void dibujarFondo(Graphics2D g) {
        if (imgFondo != null) {
            g.drawImage(imgFondo, 0, 0, ANCHO, ALTO, this);
        } else {
            // si no se cargó la imagen, fondo gris de respaldo
            g.setColor(new Color(55, 55, 55));
            g.fillRect(0, 0, ANCHO, ALTO);
        }
    }

    // Líneas amarillas a los lados y divisores blancos en movimiento
    private void dibujarCarriles(Graphics2D g) {
        Stroke original = g.getStroke();

        g.setColor(new Color(255, 200, 0));
        g.setStroke(new BasicStroke(6f));
        g.drawLine(6,        0, 6,        ALTO);
        g.drawLine(ANCHO - 6, 0, ANCHO - 6, ALTO);

        float[] dash = {30f, 20f};
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 10f, dash, offsetDash));
        int[] divisores = { ANCHO / 3, (2 * ANCHO) / 3 };
        for (int xd : divisores) {
            g.drawLine(xd, 0, xd, ALTO);
        }
        g.setStroke(original);
    }

    private void dibujarAvion(Graphics2D g) {
        if (tiempoPoder > 0) {
            // Aura azul pulsante cuando tiene el escudo activo
            g.setColor(new Color(100, 200, 255, 120 + (int)(Math.sin(tickAnimacion * 0.5) * 50)));
            g.fillOval(avion.getX() - 15, avion.getY() - 15, avion.getAncho() + 30, avion.getAlto() + 30);
        }

        if (avion.getImagen() != null) {
            g.drawImage(avion.getImagen(), avion.getX(), avion.getY(), this);
        } else {
            // Respaldo: triángulo blanco si la imagen no cargó
            g.setColor(Color.WHITE);
            int[] xs = { avion.getX(),
                         avion.getX() + avion.getAncho() / 2,
                         avion.getX() + avion.getAncho() };
            int[] ys = { avion.getY() + avion.getAlto(),
                         avion.getY(),
                         avion.getY() + avion.getAlto() };
            g.fillPolygon(xs, ys, 3);
        }
    }

    private void dibujarAves(Graphics2D g) {
        for (Ave a : aves) {
            // Animacion: desplazamiento vertical en onda y movimiento de alas
            int offsetY = (int) (Math.sin(tickAnimacion * 0.2 + a.getX()) * 4);
            int alasY = (int) (Math.sin(tickAnimacion * 0.4 + a.getX()) * 5);

            if (a.getImagen() != null) {
                g.drawImage(a.getImagen(), a.getX(), a.getY() + offsetY, this);
            } else {
                // Respaldo: cuerpo ovalado y dos alas en arco
                g.setColor(new Color(40, 40, 40));
                g.fillOval(a.getX(), a.getY() + 8 + offsetY, a.getAncho(), a.getAlto() - 10);
                g.setColor(new Color(80, 80, 80));
                g.fillArc(a.getX() - 8,                    a.getY() + alasY, 25, 18, 0, 180);
                g.fillArc(a.getX() + a.getAncho() - 17,   a.getY() + alasY, 25, 18, 0, 180);
            }
        }
    }

    private void dibujarPowerUp(Graphics2D g) {
        if (!powerUp.isActivo()) return;
        if (powerUp.getImagen() != null) {
            g.drawImage(powerUp.getImagen(), powerUp.getX(), powerUp.getY(), this);
        } else {
            // Respaldo dibujado a mano (círculo rojo para vida, estrella azul para escudo)
            int cx = powerUp.getX() + powerUp.getAncho() / 2;
            int cy = powerUp.getY() + powerUp.getAlto()  / 2;
            if (powerUp.getTipo() == PowerUp.TIPO_VIDA) {
                g.setColor(new Color(255, 50, 50));
                g.fillOval(powerUp.getX(), powerUp.getY(), powerUp.getAncho(), powerUp.getAlto());
            } else {
                g.setColor(new Color(50, 100, 255));
                dibujarEstrella(g, cx, cy, 18, 9);
            }
        }
    }

    // Dibuja una estrella de 5 puntas centrada en (cx, cy)
    private void dibujarEstrella(Graphics2D g, int cx, int cy, int rExt, int rInt) {
        int puntas = 5;
        int[] xs   = new int[puntas * 2];
        int[] ys   = new int[puntas * 2];
        for (int i = 0; i < puntas * 2; i++) {
            double angulo = Math.PI / puntas * i - Math.PI / 2;
            int r = (i % 2 == 0) ? rExt : rInt;
            xs[i] = (int) (cx + r * Math.cos(angulo));
            ys[i] = (int) (cy + r * Math.sin(angulo));
        }
        g.fillPolygon(xs, ys, puntas * 2);
    }

    // Capa azul oscuro semitransparente para simular la noche
    private void dibujarNoche(Graphics2D g) {
        if (oscurecimiento > 0f) {
            g.setColor(new Color(0, 0, 40, (int) (oscurecimiento * 255)));
            g.fillRect(0, 0, ANCHO, ALTO);
        }
    }

    // Barra superior con piloto, vidas, puntaje, tiempo y nivel
    private void dibujarHUD(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, ANCHO, 30);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.drawString("Piloto: " + nombreJugador,          10, 20);
        g.drawString("Vidas: " + vidas,                  220, 20);
        g.drawString("Puntaje: " + puntaje,              340, 20);
        g.drawString("Tiempo: " + tiempoSegundos + "s",  480, 20);
        g.drawString("Nivel: " + nivel,                  620, 20);
    }

    // Pantalla final: muestra puntaje, tiempo y el Top 3 guardado
    private void mostrarGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(0, 0, ANCHO, ALTO);

        g.setFont(new Font("Arial", Font.BOLD, 52));
        g.setColor(Color.RED);
        FontMetrics fm = g.getFontMetrics();
        String txGO = "GAME OVER";
        g.drawString(txGO, (ANCHO - fm.stringWidth(txGO)) / 2, 160);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(Color.WHITE);
        String[] lineas = {
            "Piloto: "           + nombreJugador,
            "Puntaje final: "   + puntaje + " puntos",
            "Tiempo jugado: "   + tiempoSegundos + " segundos"
        };
        int y = 210;
        for (String linea : lineas) {
            fm = g.getFontMetrics();
            g.drawString(linea, (ANCHO - fm.stringWidth(linea)) / 2, y);
            y += 28;
        }

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(new Color(255, 215, 0));
        String txTop = "--- TOP 3 PILOTOS ---";
        fm = g.getFontMetrics();
        g.drawString(txTop, (ANCHO - fm.stringWidth(txTop)) / 2, y + 15);
        y += 45;

        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(Color.WHITE);
        int pos = 1;
        for (Jugador j : Historial.getTop3()) {
            String entrada = pos + ".  " + j.getNombre()
                    + "  -  " + j.getPuntaje() + " pts  ("
                    + j.getTiempoSegundos() + "s)";
            fm = g.getFontMetrics();
            g.drawString(entrada, (ANCHO - fm.stringWidth(entrada)) / 2, y);
            y += 26;
            pos++;
        }
    }

    // =========================================================================
    //                          LOGICA POR TICK
    // =========================================================================

    /**
     * Se ejecuta en cada tick del timer principal (cada 15 ms). Mueve las entidades,
     * actualiza el ciclo día/noche y revisa colisiones contra aves y power-ups.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!enJuego) return;

        tickAnimacion++;
        if (tiempoPoder > 0) tiempoPoder--;

        avion.mover();
        offsetDash = (offsetDash + 3) % 50;

        // Ciclo dia/noche: oscurece cada 20 segundos de forma alternada
        esDeNoche = tiempoSegundos > 0 && (tiempoSegundos / 20) % 2 == 1;
        if (esDeNoche && oscurecimiento < 0.6f)     oscurecimiento += 0.01f;
        else if (!esDeNoche && oscurecimiento > 0f) oscurecimiento -= 0.01f;
        if (oscurecimiento < 0f) oscurecimiento = 0f;

        // Power-up: mover y detectar colision
        if (powerUp.isActivo()) {
            powerUp.caer();
            if (avion.getBounds().intersects(powerUp.getBounds())) {
                if (powerUp.getTipo() == PowerUp.TIPO_VIDA) {
                    if (vidas < 5) vidas++;
                    puntaje += 50;
                } else if (powerUp.getTipo() == PowerUp.TIPO_ESCUDO) {
                    puntaje += 20;
                    tiempoPoder = 300; // ~4.5 seg de escudo activo (300 ticks de 15 ms)
                }
                powerUp.recoger();
                SoundManager.reproducirSonido("powerup.wav");
            }
        }

        // Aves: mover y detectar colision
        for (Ave a : aves) {
            boolean salio = a.caer();
            if (salio) {
                a.reposicionar(velocidadMin, velocidadMax, aves);
            }
            if (avion.getBounds().intersects(a.getBounds())) {
                if (tiempoPoder <= 0) {
                    SoundManager.reproducirSonido("colision.wav");
                    vidas--;
                    a.reposicionar(velocidadMin, velocidadMax, aves);
                    if (vidas <= 0) {
                        terminarJuego();
                        break;
                    }
                } else {
                    // Si el poder esta activo, se destruye el ave sin perder vida y da mas puntos
                    puntaje += 10;
                    SoundManager.reproducirSonido("colision.wav");
                    a.reposicionar(velocidadMin, velocidadMax, aves);
                }
            }
        }

        repaint();
    }

    /**
     * Termina la partida: para todos los timers, corta la música, suena el game over,
     * guarda el puntaje en el historial y muestra el botón para volver al inicio.
     */
    private void terminarJuego() {
        enJuego = false;
        detenerTimers();
        SoundManager.detenerMusica();
        SoundManager.reproducirSonido("gameover.wav");
        Historial.guardarPuntaje(new Jugador(nombreJugador, puntaje, tiempoSegundos));
        btnVolver.setVisible(true);
        repaint();
    }

    // =========================================================================
    //                          INPUT DE TECLADO
    // =========================================================================

    // Adaptador interno que reenvía las teclas al avión mientras la partida esté activa
    private class TAdapter extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            if (enJuego) {
                avion.keyPressed(e);
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            if (enJuego) {
                avion.keyReleased(e);
            }
        }
    }
}
