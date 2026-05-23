package controlador;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import modelo.Jugador;

/**
 * Maneja el guardado y la lectura del historial de partidas.
 * Los puntajes se guardan en un archivo de texto (puntajes.txt),
 * una línea por jugador con el formato: nombre,puntaje,tiempo
 */
public class Historial {

    private static final String ARCHIVO = "puntajes.txt";

    /**
     * Agrega un jugador al historial y lo guarda en el archivo.
     */
    public static void guardarPuntaje(Jugador j) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO, true))) {
            pw.println(j.getNombre() + "," + j.getPuntaje() + "," + j.getTiempoSegundos());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Lee todos los jugadores guardados. Si el archivo no existe o falla la lectura
     * devuelve una lista vacía (así no se rompe la primera vez que se juega).
     */
    public static List<Jugador> leerTodos() {
        File f = new File(ARCHIVO);
        if (!f.exists()) return new ArrayList<>();
        List<Jugador> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(",");
                if (partes.length == 3) {
                    String nombre = partes[0];
                    int puntaje  = Integer.parseInt(partes[1]);
                    int tiempo   = Integer.parseInt(partes[2]);
                    lista.add(new Jugador(nombre, puntaje, tiempo));
                }
            }
        } catch (Exception e) {
            return new ArrayList<>();
        }
        return lista;
    }

    /**
     * Devuelve los 3 mejores puntajes ordenados de mayor a menor.
     */
    public static List<Jugador> getTop3() {
        return leerTodos().stream()
                .sorted((j1, j2) -> Integer.compare(j2.getPuntaje(), j1.getPuntaje()))
                .limit(3)
                .collect(Collectors.toList());
    }
}
