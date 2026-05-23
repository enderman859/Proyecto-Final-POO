package modelo;

/**
 * Datos de un jugador al terminar una partida. Se guarda en puntajes.txt
 * a través de la clase Historial.
 */
public class Jugador {

    private String nombre;
    private int puntaje;
    private int tiempoSegundos;

    public Jugador(String nombre, int puntaje, int tiempoSegundos) {
        this.nombre = nombre;
        this.puntaje = puntaje;
        this.tiempoSegundos = tiempoSegundos;
    }

    public String getNombre() { return nombre; }
    public int getPuntaje() { return puntaje; }
    public int getTiempoSegundos() { return tiempoSegundos; }
}
