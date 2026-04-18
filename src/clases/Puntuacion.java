package clases;

public class Puntuacion {
	//para manejar las putuaciones y lo que vendria a ser 
	String nombre;
    int puntos;

    public Puntuacion(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
    }
    
    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }
}
