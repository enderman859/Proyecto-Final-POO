package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Pantalla con las instrucciones del juego: reglas, controles, puntaje, power-ups
 * y el ciclo de día y noche.
 */
public class PantallaInstrucciones extends JPanel {

    public PantallaInstrucciones(ActionListener alVolver) {
        setLayout(new BorderLayout());
        setBackground(new Color(15, 25, 60));

        add(crearEncabezado(),      BorderLayout.NORTH);
        add(crearContenido(),       BorderLayout.CENTER);
        add(crearPiePagina(alVolver), BorderLayout.SOUTH);
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(10, 15, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        JLabel titulo = new JLabel("INSTRUCCIONES DEL JUEGO", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(new Color(255, 220, 50));
        panel.add(titulo);
        return panel;
    }

    // Panel con todas las secciones de instrucciones, envuelto en un scroll por si el contenido crece
    private JScrollPane crearContenido() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(20, 35, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        agregarSeccion(panel, "OBJETIVO",
            "Eres el piloto de un avion comercial que vuela sobre 3 carriles.\n" +
            "Debes sobrevivir el mayor tiempo posible esquivando las palomas\n" +
            "que caen desde la parte superior de la pantalla.");

        agregarSeccion(panel, "CONTROLES",
            "Flecha Izquierda : Mover el avion al carril de la izquierda\n" +
            "Flecha Derecha   : Mover el avion al carril de la derecha\n" +
            "El movimiento es instantaneo entre carriles.");

        agregarSeccion(panel, "SISTEMA DE PUNTUACION",
            "Sobrevivir 1 segundo              +10 puntos\n" +
            "Recoger Corazon (Vida)            +50 puntos y +1 vida\n" +
            "Recoger Estrella (Escudo)         +20 puntos\n" +
            "Destruir ave con escudo activo    +10 puntos por ave\n" +
            "Colisionar con una paloma         -1  vida");

        agregarSeccion(panel, "SISTEMA DE VIDAS",
            "Comienzas con 3 vidas.\n" +
            "Perder todas las vidas termina la partida.\n" +
            "Puedes acumular hasta 5 vidas recogiendo power-ups.");

        agregarSeccion(panel, "POWER-UPS",
            "Aparecen cada 15 segundos al azar. Existen dos tipos:\n" +
            "Corazon (Vida): Otorga +1 vida (maximo 5) y +50 puntos.\n" +
            "Estrella (Escudo): Otorga +20 puntos y un aura de invencibilidad\n" +
            "temporal (~4.5 seg). Con el escudo activo, chocar con aves\n" +
            "da +10 puntos por ave y las destruye sin restarte vidas.");

        agregarSeccion(panel, "DIFICULTAD PROGRESIVA",
            "Cada 10 segundos el juego sube de nivel.\n" +
            "Las palomas caen cada vez mas rapido con cada nivel.");

        agregarSeccion(panel, "CICLO DIA / NOCHE",
            "Cada 20 segundos el cielo se oscurece simulando la caida de la noche.\n" +
            "Luego amanece de nuevo. El ciclo se repite continuamente.");

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(20, 35, 80));
        return scroll;
    }

    // Agrega un título resaltado seguido del contenido (separado por saltos de línea)
    private void agregarSeccion(JPanel panel, String titulo, String contenido) {
        JLabel lblTitulo = new JLabel("- " + titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitulo.setForeground(new Color(255, 200, 50));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTitulo);
        panel.add(Box.createVerticalStrut(4));

        for (String linea : contenido.split("\n")) {
            JLabel lbl = new JLabel("   " + linea);
            lbl.setFont(new Font("Arial", Font.PLAIN, 13));
            lbl.setForeground(new Color(200, 215, 255));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(lbl);
        }
        panel.add(Box.createVerticalStrut(16));
    }

    private JPanel crearPiePagina(ActionListener alVolver) {
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pie.setBackground(new Color(10, 15, 40));
        pie.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnVolver = new JButton("Volver al Inicio");
        btnVolver.setFont(new Font("Arial", Font.BOLD, 14));
        btnVolver.setBackground(new Color(70, 70, 70));
        btnVolver.setForeground(Color.WHITE);
        btnVolver.setFocusPainted(false);
        btnVolver.setBorderPainted(false);
        btnVolver.setPreferredSize(new Dimension(185, 36));
        btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(alVolver);
        pie.add(btnVolver);
        return pie;
    }
}
