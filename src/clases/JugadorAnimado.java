package clases;

import java.util.HashMap;

import implementacion.Juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class JugadorAnimado extends Entidad{
	
	private int velocidadX = 4;
	private int velocidadY = 2;
	private HashMap<String, Animacion> animaciones;
	private String animacionActual;
	private int puntuacion = 0;
	private boolean muerto = false;
	
	//esto es porque sino cuando un enemigo me atacaba perdia aunque tuviera vidas completas
	//esto arruinaba el sistema de vidas
	private boolean invulnerable = false;
	private double tiempoInvulnerable = 0;
	private final double DURACION_INVULNERABLE = 1.0; // 1 segundo
	
	//Coordenadas para el fragmento de la imagen a pintar
	private int xImagen;
	private int yImagen;
	private int anchoImagen;
	private int altoImagen;
	
	//para las esferas
	private int esferas = 0;
	
	//se viene lo bueno, el apartado de vidas
	private int vidas = 3;
	
	public JugadorAnimado(int x, int y, String indiceImagen, int velocidadX, int velocidadY, String animacionActual) {
		super(x, y, indiceImagen);
		this.velocidadX = velocidadX;
		this.velocidadY = velocidadY;
		this.animacionActual = animacionActual;
		inicializarAnimaciones();
	}
	
	public int getVelocidadX() {
		return velocidadX;
	}
	public void setVelocidadX(int velocidadX) {
		this.velocidadX = velocidadX;
	}
	
	public int getVelocidadY() {
		return velocidadY;
	}
	public void setVelocidadY(int velocidadY) {
		this.velocidadY = velocidadY;
	}
	
	public double getX() {
		return x;
	}
	public void setX(int x) {
		this.x = x;
	}
	public double getY() {
		return y;
	}
	public void setY(int y) {
		this.y = y;
	}
	public String getIndiceImagen() {
		return imagen;
	}
	public void setIndiceImagen(String indiceImagen) {
		this.imagen = indiceImagen;
	}
	
	public boolean isMuerto() {
	    return muerto;
	}

	public void setMuerto(boolean muerto) {
	    this.muerto = muerto;
	}
	
	//Obtener las coordenas del fragmento de la imagen a pintar
	public void actualizarAnimacion(double t) {
		Rectangle coordenadasActuales = this.animaciones.get(animacionActual).calcularFrame(t);
		this.xImagen = (int)coordenadasActuales.getX();
		this.yImagen = (int)coordenadasActuales.getY();
		this.anchoImagen = (int)coordenadasActuales.getWidth();
		this.altoImagen = (int)coordenadasActuales.getHeight();
	}
	
	//nuevo movimiento, antes ya se podia en diagonal, este lo unico que hace 
	//es que no se salga de la pantalla
	public void mover(){

	    int dx = 0;
	    int dy = 0;

	    if (Juego.derecha) 
	    	dx += velocidadX;
	    if (Juego.izquierda)
	    	dx -= velocidadX;
	    if (Juego.arriba)
	    	dy -= velocidadY;
	    if (Juego.abajo)
	    	dy += velocidadY;

	    this.x += dx;
	    this.y += dy;
	    
	    // Evitar que diagonal sea más rápida
	    if (dx != 0 && dy != 0) {
	        dx *= 2;
	        dy *= 2;
	    }

	    this.x += dx;
	    this.y += dy;

	    // limites para que no se salga, es una prueba aun
	    if (this.x < 0) this.x = 0;
	    if (this.x > 1000) this.x = 1000;
	    if (this.y < 0) this.y = 0;
	    //para que no sea excesivo 
	    if (this.y > 450) this.y = 450;
	}
	
	public void pintar(GraphicsContext graficos) {
		if (invulnerable) {
	        if ((System.currentTimeMillis() / 100) % 2 == 0) {
	            return;
	        }
	    }
		
		graficos.drawImage(
				Juego.imagenes.get(this.imagen), 
				this.xImagen, this.yImagen, 
				this.anchoImagen, this.altoImagen,
				this.x, this.y,
				this.anchoImagen, this.altoImagen
		);
		//graficos.fillRect(this.x, this.y, this.anchoImagen, this.altoImagen);
		graficos.fillText("Puntuacion " + puntuacion, 500, 400);
	}
	
	public Rectangle obtenerRectangulo() {
		return new Rectangle(this.x, this.y, this.anchoImagen, this.altoImagen);
	}
	
	public void inicializarAnimaciones() {
			animaciones = new HashMap<String, Animacion>();
			Rectangle coordenadasCorrer[]= {
					new Rectangle(13, 229, 75,68),
					new Rectangle(100,229, 75,68),
					new Rectangle(171,229, 75,68),
					new Rectangle(230,229, 75,68),
					new Rectangle(287,224, 75,73),
					new Rectangle(423,229, 75,68),
					new Rectangle(500,229, 75,68),
					new Rectangle(576,229, 75,68),
					new Rectangle(640,229, 75,68),
					new Rectangle(699,229, 75,68),
					new Rectangle(764,229, 75,68),
					new Rectangle(836,229, 75,73),
					new Rectangle(907,229, 75,68)
				
			};
			
			
			Animacion animacionCorrer = new Animacion("correr",coordenadasCorrer,0.05);
			animaciones.put("correr",animacionCorrer);
			
			Rectangle coordenadasDescanso[] = {
					new Rectangle(26, 16, 63,73),
					new Rectangle(89,16, 63,73),
					new Rectangle(154,16, 63,73),
					new Rectangle(226,16, 63,73)
			};
			Animacion animacionDescanso = new Animacion("descanso",coordenadasDescanso,0.2);
			animaciones.put("descanso",animacionDescanso);
	}
	
	public void verificarColisiones(Item item) {
		if (this.obtenerRectangulo().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
				System.out.println("Estan colisionando");
				if (!item.isCapturado())
					this.puntuacion++;
				item.setCapturado(true);				
		}
	}
	
	//para las esferas
	public void sumarEsfera() {
	    esferas++;
	    System.out.println("Esferas: " + esferas);
	}
	
	public int getEsferas() {
	    return esferas;
	}
	
	//cuando el jugador el colisionado debe perder vida y volverse intocable para que no pierda todas sus vidas
	public void golpeado(double tiempoActual) {
	    if (!invulnerable) {
	        vidas--;
	        invulnerable = true;
	        tiempoInvulnerable = tiempoActual;
	        System.out.println("Golpeado pierde una vida. Vidas: " + vidas);
	    }
	}
	
	//para el tiempo de invulnerabilidad
	public void actualizarInvulnerabilidad(double tiempoActual) {
	    if (invulnerable && (tiempoActual - tiempoInvulnerable > DURACION_INVULNERABLE)) {
	        invulnerable = false;
	    }
	}
	
	//para las vidas
	public void perderVida() {
	    vidas--;
	}

	public void sumarVida() {
	    vidas++;
	}

	public void sumarTresVidas() {
	    vidas += 3;
	}

	public int getVidas() {
	    return vidas;
	}
}


