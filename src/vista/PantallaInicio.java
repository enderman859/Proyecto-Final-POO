package vista;

import modelo.ResourceLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Pantalla de bienvenida. Muestra el título del juego, el logo de la UAM,
 * los integrantes del equipo, el campo para el nombre del jugador y los botones
 * de iniciar e instrucciones.
 */
public class PantallaInicio extends JPanel {

    private final JTextField campoNombre;

    public PantallaInicio(ActionListener alIniciar, ActionListener alInstrucciones) {
        setLayout(new BorderLayout());

        campoNombre = new JTextField("Piloto");
        campoNombre.setFont(new Font("Arial", Font.PLAIN, 14));
        campoNombre.setHorizontalAlignment(JTextField.CENTER);

        add(crearPanelCentral(alIniciar, alInstrucciones), BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Image imgFondo = ResourceLoader.cargarImagen("fondo.png");
        if (imgFondo != null) {
            g.drawImage(imgFondo, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(new Color(15, 25, 60));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private JPanel crearPanelCentral(ActionListener alIniciar, ActionListener alInstrucciones) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                // Fondo semi-transparente oscuro para dar contraste a los textos
                // blancos/amarillos
                g.setColor(new Color(0, 0, 20, 140));
                g.fillRoundRect(40, 20, getWidth() - 80, getHeight() - 40, 30, 30);
                super.paintComponent(g);
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        panel.add(crearLogo());
        panel.add(Box.createVerticalStrut(8));

        JLabel titulo = new JLabel("ESQUIVA LAS AVES", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 42));
        titulo.setForeground(new Color(255, 220, 50));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titulo);

        JLabel subtitulo = new JLabel("¡Piloto, evita las palomas!", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Arial", Font.ITALIC, 15));
        subtitulo.setForeground(new Color(180, 200, 255));
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(subtitulo);
        panel.add(Box.createVerticalStrut(22));

        String[] info = {
                "Programación Orientada a Objetos",
                "Universidad Autónoma de Manizales",
                "",
                "Integrantes:",
                "   • Juan Alejandro Henao Alzate",
                "   • Mariana Gutierrez Calle"
        };
        for (String linea : info) {
            JLabel lbl = new JLabel(linea, SwingConstants.CENTER);
            lbl.setFont(new Font("Arial", linea.startsWith("   •") ? Font.PLAIN : Font.BOLD, 13));
            lbl.setForeground(linea.isEmpty() ? Color.GRAY : new Color(200, 220, 255));
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(lbl);
        }
        panel.add(Box.createVerticalStrut(18));

        JLabel lblNombre = new JLabel("Ingresa tu nombre de piloto:");
        lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblNombre);
        panel.add(Box.createVerticalStrut(5));

        campoNombre.setMaximumSize(new Dimension(240, 32));
        campoNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(campoNombre);
        panel.add(Box.createVerticalStrut(18));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panelBotones.setOpaque(false);
        panelBotones.add(crearBoton("Iniciar", new Color(34, 139, 34), alIniciar));
        panelBotones.add(crearBoton("Instrucciones", new Color(30, 100, 170), alInstrucciones));
        panelBotones.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(panelBotones);

        return panel;
    }

    // Si existe el logo_uam.png lo carga; si no, muestra el texto "UAM" como respaldo.
    private JLabel crearLogo() {
        Image imgLogo = ResourceLoader.cargarImagen("logo_uam.png");
        if (imgLogo != null && imgLogo.getWidth(null) > 0) {
            // Se ajusta la anchura a 220 y la altura a -1 para mantener la relacion de
            // aspecto
            Image logoEsc = imgLogo.getScaledInstance(220, -1, Image.SCALE_SMOOTH);
            JLabel logo = new JLabel(new ImageIcon(logoEsc));
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);
            return logo;
        }
        JLabel logo = new JLabel("UAM", SwingConstants.CENTER);
        logo.setFont(new Font("Arial", Font.BOLD, 30));
        logo.setForeground(new Color(255, 180, 0));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        return logo;
    }

    private JButton crearBoton(String texto, Color color, ActionListener accion) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(165, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(accion);
        return btn;
    }

    /**
     * Devuelve el nombre que escribió el jugador. Si el campo está vacío usa "Piloto"
     * para que la partida siempre tenga un nombre asociado.
     */
    public String getNombreJugador() {
        String nombre = campoNombre.getText().trim();
        return nombre.isEmpty() ? "Piloto" : nombre;
    }
}
