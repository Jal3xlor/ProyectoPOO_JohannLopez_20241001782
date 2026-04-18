package clases;

import implementacion.Juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Entidad {

    public double x;
    public double y;
    public String imagen;

    public Entidad(double x, double y, String imagen) {
        this.x = x;
        this.y = y;
        this.imagen = imagen;
    }

    public void pintar(GraphicsContext graficos) {
        graficos.drawImage(Juego.imagenes.get(imagen), x, y);
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, 40, 40);
    }

    public double getX() { return x; }
    public double getY() { return y; }

    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    public String getImagen() { return imagen; }
}
