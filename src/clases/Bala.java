package clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bala {

	private double x;
    private double y;
    private double dx;
    private double dy;
    private int velocidad = 5;
    private int ancho = 5;
    private int alto = 10;

    private boolean esEco = false;
    public double getX() { return x; }
    public double getY() { return y; }

    public Bala(double x, double y, double dx, double dy) {
        this.x = x;
        this.y = y;

        this.dx = dx;
        this.dy = dy;

        // normalizar dirección (para diagonales)
        double magnitud = Math.sqrt(dx*dx + dy*dy);
        if (magnitud != 0) {
            this.dx = dx / magnitud;
            this.dy = dy / magnitud;
        }
    }
    
    public Bala(double x, double y, double dx, double dy, boolean esEco) {
        this.x = x;
        this.y = y;
        this.esEco = esEco;

        double magnitud = Math.sqrt(dx*dx + dy*dy);
        if (magnitud != 0) {
            this.dx = dx / magnitud;
            this.dy = dy / magnitud;
        }
    }

    public void mover() {
        x += dx * velocidad;
        y += dy * velocidad;
       System.out.println("bala moviendose");
    }

    public void pintar(GraphicsContext graficos) {

        if (esEco) {
            graficos.setFill(Color.PURPLE);
            graficos.fillRect(x, y, 15, 15);
        } else {
            graficos.setFill(Color.BLUE);
            graficos.fillRect(x, y, ancho, alto);
        }
    }

    public boolean fueraDePantalla() {
        return y < 0;
    }
}