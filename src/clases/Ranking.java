package clases;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class Ranking {
	//definiendo el archivo en donde se guardaran las puntuaciones
    private static final String ARCHIVO = "./puntuaciones.txt";
    
    //funcion para guardar esa puntuacion
    public static void guardarPuntuacion(String nombre, int puntos) {

        ArrayList<Puntuacion> lista = cargarPuntuaciones();

        lista.add(new Puntuacion(nombre, puntos));

        // ordena de mayor a menor puntuacion
        lista.sort((a, b) -> b.getPuntos() - a.getPuntos());

        // deja solo el top10 en el .txt
        if (lista.size() > 10) {
            lista = new ArrayList<>(lista.subList(0, 10));
        }

        guardarEnArchivo(lista);
    }

    //funcion que ayuda para cargar las puntuaciones al txt
    public static ArrayList<Puntuacion> cargarPuntuaciones() {

        ArrayList<Puntuacion> lista = new ArrayList<>();

        try
        //buferedreader para el archivo, con un try catch como lo indica cada estructura
        (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO))) {
        	String linea;
        	while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(",");
                if (partes.length < 2) continue;

                String nombre = partes[0];
                int puntos = Integer.parseInt(partes[1]);

                lista.add(new Puntuacion(nombre, puntos));
            }

        } catch (IOException e) {
            System.out.println("No hay archivo aún");
        }

        return lista;
    }

    //para que se guarden las puntuaciones que deben ser
    private static void guardarEnArchivo(ArrayList<Puntuacion> lista) {

        try
        (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO))) {
        	for (Puntuacion p : lista) {
                bw.write(p.getNombre() + "," + p.getPuntos());
                bw.newLine();
            }
        }catch (IOException e) {
            e.printStackTrace();
        }
    }
    
	//aun sin usar 
	public static String obtenerRankingTexto() {

	    ArrayList<Puntuacion> lista = cargarPuntuaciones();

	    String texto = "TOP 10:\n";

	    for (int i = 0; i < lista.size(); i++) {
	        Puntuacion p = lista.get(i);
	        texto += (i + 1) + ". " + p.getNombre() + " - " + p.getPuntos() + "\n";
	    }

	    return texto;
	}
	
}
