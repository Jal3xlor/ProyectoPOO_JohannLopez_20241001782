package clases;

import java.util.ArrayList;

import implementacion.Juego;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.shape.Rectangle;

public class Enemigo extends Entidad{

    protected double velocidad;
    protected String mensajeMuerte;
    private Juego juego;
    
    //esto es para las balas del esqueleto
    private ArrayList<Bala> balas;
    private double tiempoUltimoDisparo = 0;
    private double retrasoDisparo;
    
    //para el jefe :v
    private int vida = 25;
    private boolean esJefe = false;

    public Enemigo(double x, double y, double velocidad, String imagen, String mensajeMuerte, Juego juego) {
        super(x, y, imagen);
        this.velocidad = velocidad;
        this.mensajeMuerte = mensajeMuerte;
        this.juego = juego;
        this.balas = new ArrayList<>();
    }
    
    public Enemigo(double x, double y, double velocidad, String imagen, String mensajeMuerte, Juego juego, double retrasoDisparo){
    	super(x, y, imagen);
        this.velocidad = velocidad;
        this.mensajeMuerte = mensajeMuerte;
        this.juego = juego;
        
        this.retrasoDisparo = retrasoDisparo;
        this.tiempoUltimoDisparo = -retrasoDisparo;
        this.balas = new ArrayList<>();
    }
    
    public Enemigo(double x, double y, double velocidad, String imagen, String mensajeMuerte, Juego juego, boolean esJefe){
    	super(x, y, imagen);
        this.velocidad = velocidad;
        this.mensajeMuerte = mensajeMuerte;
        this.juego = juego;

        this.esJefe = esJefe;

        if (esJefe) {
            this.vida = 25;
        }

        this.balas = new ArrayList<>();
    }
    
    public boolean golpearJefe(){
        if (esJefe){
            vida--;
            return vida <= 0;
        }
        return true; // enemigo normal muere de un golpe warden de 25 xd
    }

    public int getVida(){
        return vida;
    }

    public boolean esJefe(){
        return esJefe;
    }
    
    public void moverHaciaJugador(double jugadorX, double jugadorY) {

    	if (esJefe) {
    	    double dx = jugadorX - x;
    	    double dy = jugadorY - y;

    	    double distancia = Math.sqrt(dx*dx + dy*dy);

    	    if (distancia != 0) {
    	        dx /= distancia;
    	        dy /= distancia;
    	    }

    	    x += dx * velocidad;
    	    y += dy * velocidad;
    	    return;
    	}
    	
        double dx = jugadorX - x;
        double dy = jugadorY - y;

        double distancia = Math.sqrt(dx*dx + dy*dy);

        // antes de este if los enemigos se movian al jugador apenas empezaba xd
        if (distancia < 200) {

            if (distancia != 0) {
                dx /= distancia;
                dy /= distancia;
            }

            x += dx * velocidad;
            y += dy * velocidad;
        }
    }
    
    public String getMensajeMuerte() {
        return mensajeMuerte;
    }

    public void pintar(GraphicsContext graficos) {
        graficos.drawImage(Juego.imagenes.get(imagen), x, y);
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, 40, 40);
    }

    public boolean verificarColisionJugador(JugadorAnimado jugador) {

        if (this.obtenerRectangulo().intersects(jugador.obtenerRectangulo().getBoundsInLocal())) {
        	return true;
        }

        return false;
    }
    
    //funcion especial del esqueleto DISPARAR PIUM PIUM
    public void disparar(double jugadorX, double jugadorY, double tiempoActual) {
    	if (Juego.juegoTerminado) return;
        // SOLO EL ESQUELETO DEBE SINO SE VUELVE UN RELAJO AJAJAJAJ
        if (!imagen.equals("esqueleto") && !esJefe) return;

        if (esJefe) {

            if (tiempoActual - tiempoUltimoDisparo < 3) return;

            double dx = jugadorX - x;
            double dy = jugadorY - y;

            balas.add(new Bala(x + 20, y + 20, dx, dy, true)); // eco

            tiempoUltimoDisparo = tiempoActual;
            return;
        }
        
        // ESTE ES EL TIEMPO DE ESPERA, ANTES NO TENIA Y PUES PUFF
        if (tiempoActual - tiempoUltimoDisparo < 2) return;

        double dx = jugadorX - x;
        double dy = jugadorY - y;

        double distancia = Math.sqrt(dx*dx + dy*dy);

        // PARA QUE DISPARE SI Y SOLO SI ESTA CERCA, SINO DISPARA COMO SI FUERA FRANCOTIRADOR
        if (distancia <= 300) {

            balas.add(new Bala(x + 20, y + 20, dx, dy));

            tiempoUltimoDisparo = tiempoActual;
            //PRUEBA PARA SABER SI FUNCIONO
            System.out.println("Esqueleto disparó");
        }
    }
    
    //Para que el esqueleto pueda eliminar debe tener balas que eliminen al jugador
    //esta funcion hace eso
    public void actualizarBalas(JugadorAnimado jugador, double tiempoActual) {
    	
    	//para que verifique si ya termino, antes si el esqueleto me eliminaba
    	//seguia ejecutandose y aparecian demasiadas indicaciones de muerte
    	if (Juego.juegoTerminado) return;
    	
        for (int i = 0; i < balas.size(); i++) {

            Bala bala = balas.get(i);
            bala.mover();

            // colisión con jugador
            if (jugador.obtenerRectangulo().intersects(
                    new Rectangle(bala.getX(), bala.getY(), 5, 10).getBoundsInLocal()
            )) {
            	if (Juego.juegoTerminado) return;

                System.out.println("Jugador ha sido impactado por una flecha");
                juego.getJugador().golpeado(tiempoActual);

                if (juego.getJugador().getVidas() <= 0) {
                    juego.mostrarPantallaFinal("Jugador ha sido impactado por una flecha");
                }
                return;
            }
        }

        balas.removeIf(b -> b.fueraDePantalla());
    }
    
    //funcion para que aparezcan las balas flechas del esqueleto
    public void pintarBalas(GraphicsContext graficos) {
        for (Bala b : balas) {
            b.pintar(graficos);
        }
    }
    
    public String getImagen() {
        return imagen;
    }
    
}