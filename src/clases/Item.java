package clases;

import implementacion.Juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Item extends Entidad{
	
	private int ancho;
	private int alto;
	private boolean capturado;
	public Item(int x, int y, int ancho, int alto, String indiceImagen) {
		  super(x, y, indiceImagen);
		this.ancho = ancho;
		this.alto = alto;
	}
	
	public void pintar(GraphicsContext graficos) {
		if (!capturado)
			graficos.drawImage(Juego.imagenes.get(imagen), this.x, this.y);
		//graficos.fillRect(this.x, this.y, 18, 18);
	}
	
	public Rectangle obtenerRectangulo() {
		return new Rectangle(this.x, this.y, 18, 18);
	}

	public boolean isCapturado() {
		return capturado;
	}

	public void setCapturado(boolean capturado) {
		this.capturado = capturado;
	}
	
	public void setY(int y) {
	    this.y = y;
	}
	
	public double getY() {
	    return (int)y;
	}
	
	public String getIndiceImagen() {
	    return imagen;
	}
}
