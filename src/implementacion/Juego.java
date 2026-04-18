package implementacion;

import java.util.ArrayList;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;

import clases.Bala;
import clases.Enemigo;
import clases.Item;
import clases.JugadorAnimado;
import clases.Puntuacion;
import clases.Ranking;
import clases.Tile;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class Juego extends Application{
	private Scene escena;
	private Group root;
	private Canvas canvas;
	private GraphicsContext graficos;
	private int puntuacion = 0;
	//private Jugador jugador;
	private JugadorAnimado jugadorAnimado;
	public static boolean derecha=false;
	public static boolean izquierda=false;
	public static boolean arriba=false;
	public static boolean abajo=false;
	public static HashMap<String, Image> imagenes; //Shift+Ctrl+O
	private Item item;
	private Item item2;
	//private ArrayList<Image> imagenes;
	private ArrayList<Bala> balas;
	private ArrayList<Enemigo> enemigos;
	private ArrayList<Tile> tiles;
	
	private boolean muerto = false;
	//fondo
	private double fondoY = 0;
	private double velocidadFondo = 1.5;

	//para agregarle al scroll cosas como velocidad y para que se mueva, asi como los enemigos
    private double velocidadScroll = 1.0;
    private final int LIMITE_SCROLL = 400;
    private ArrayList<Enemigo> enemigosPendientes;
    private ArrayList<Item> esferas;
    private ArrayList<Item> esferasPendientes;
    
    //para el sistema de vidas
    private ArrayList<Item> vidasExtra;
    private ArrayList<Item> vidasExtraPendientes;
    
    //para las puntuaciones
    private final int PUNTOS_ENEMIGO = 10;
    private final int PUNTOS_ESQUELETO = 15;
    private final int PUNTOS_ESFERA = 10;
    private final int PUNTOS_VIDA = 5;
    private final int PUNTOS_PAQUETE = 10;
    private final int PUNTOS_JEFE = 150;
    
    //esto esta pensado para el evento del jefe final solo si se cumplen ciertos requisitos
    private boolean eventoJefeActivado = false;
    private boolean jefeActivo = false;
    private boolean jefeDerrotado = false;

    //para el evento final
    private Enemigo jefeWarden;
    private Item cuenco;
    private Item cuencoFinal;
    private boolean puedeInvocarJefe = false;
    private boolean cuencoFinalActivo = false;
    private boolean wardenMuerto = false;
    
    //ganando el juego
    private boolean juegoGanado = false;
	
	//para terminar el juego
	public static boolean juegoTerminado = false;
	private double tiempoVictoria = 0;
	private boolean temporizadorVictoriaActivo = false;
	
	//esto es para el nuevo uso que le estoy dando a las teclas para moverse
	private HashSet<KeyCode> teclasPresionadas = new HashSet<>();
	
	private int[][] mapa = {
			{0,0,1,3,0,0,0},
			{4,0,0,0,0,0,0},
			{4,0,0,0,0,0,0},
			{4,0,0,0,0,0,0},
			{4,0,0,0,0,6,0},
			{4,0,0,2,666,4,0},
			{4,0,0,0,1,4,0},
			{5,0,0,0,0,5,0},
			{0,0,0,0,0,0,0},
			{0,0,0,0,0,0,0}
	};
	
	public static void main(String[] args) {
		System.out.println("ahora tiene herencia o no");
		launch(args);
	}

	@Override
	public void start(Stage ventana) throws Exception {
		inicializarComponentes();
		graficos = canvas.getGraphicsContext2D();
		root.getChildren().add(canvas);
		ventana.setScene(escena);
		ventana.setTitle("Juego super genial");
		gestionarEventos();
		ventana.show();
		cicloJuego();		
	}
	
	public void inicializarComponentes() {
		//jugador = new Jugador(-50,400,"goku",1);
		jugadorAnimado = new JugadorAnimado(50,400,"megaman",2,1, "correr");
		root = new Group();
		escena = new Scene(root,1000,500);
		canvas  = new Canvas(1000,500);
		imagenes = new HashMap<String,Image>();
		item = new Item(150,200,0,0,"item");
		item2 = new Item(200,200,0,0,"item");
		balas = new ArrayList<>();
		enemigos = new ArrayList<>();
		enemigosPendientes = new ArrayList<>();
		esferas = new ArrayList<>();
		esferasPendientes = new ArrayList<>();
		vidasExtra = new ArrayList<>();
		vidasExtraPendientes = new ArrayList<>();
		
		// crea a los enemigos
		enemigosPendientes.add(new Enemigo(200, -150, 1, "creeper", "Jugador explotó por creeper", this));
		enemigosPendientes.add(new Enemigo(400, -500, 1.5, "zombie", "Jugador fue herido por zombie",this));
		enemigosPendientes.add(new Enemigo(600, 50, 1, "oso", "Jugador fue rasgado por un oso", this));
		enemigosPendientes.add(new Enemigo(300, -900, 0, "esqueleto", "Jugador ha sido impactado por una flecha",this));
		
		// una vida antes del esqueleto
		vidasExtraPendientes.add(new Item(500, -800, 0, 0, "vida-extra"));

		//las respectivas esferas de estos enemigos
		esferasPendientes.add(new Item(250, -150, 0, 0, "item"));
		esferasPendientes.add(new Item(450, -500, 0, 0, "item"));
		esferasPendientes.add(new Item(650, -50, 0, 0, "item"));
		esferasPendientes.add(new Item(350, -860, 0, 0, "item"));
		
		// horda de osos resguardando una esfera
		enemigosPendientes.add(new Enemigo(200, -1100, 1.5, "oso", "Jugador fue rasgado por un oso",this));
		enemigosPendientes.add(new Enemigo(300, -1100, 1.5, "oso", "Jugador fue rasgado por un oso", this));
		enemigosPendientes.add(new Enemigo(400, -1100, 1.5, "oso", "Jugador fue rasgado por un oso",this));
		enemigosPendientes.add(new Enemigo(500, -1100, 1.5, "oso", "Jugador fue rasgado por un oso",this));
		esferasPendientes.add(new Item(350, -1050, 0, 0, "item"));
		
		//horda de zombies y su esfera
		enemigosPendientes.add(new Enemigo(200, -1400, 1.5, "zombie", "Jugador fue herido por zombie", this));
		enemigosPendientes.add(new Enemigo(300, -1400, 1.5, "zombie", "Jugador fue herido por zombie", this));
		enemigosPendientes.add(new Enemigo(400, -1400, 1.5, "zombie", "Jugador fue herido por zombie", this));
		enemigosPendientes.add(new Enemigo(500, -1400, 1.5, "zombie", "Jugador fue herido por zombie", this));
		esferasPendientes.add(new Item(350, -1380, 0, 0, "item"));
		
		// antes de la horda de esqueletos
		vidasExtraPendientes.add(new Item(600, -1900, 0, 0, "vida-extra"));

		
		//horda de esqueletos y su esfera
		enemigosPendientes.add(new Enemigo(400, -2000, 0, "esqueleto", "Jugador ha sido impactado por una flecha", this,0));
		enemigosPendientes.add(new Enemigo(450, -2020, 0, "esqueleto", "Jugador ha sido impactado por una flecha", this, 0.5));
		enemigosPendientes.add(new Enemigo(500, -2040, 0, "esqueleto", "Jugador ha sido impactado por una flecha", this,1.0));
		enemigosPendientes.add(new Enemigo(500, -2060, 0, "esqueleto", "Jugador ha sido impactado por una flecha", this,1.5));
		esferasPendientes.add(new Item(350, -1980, 0, 0, "item"));
		
		// antes del jefe final (paquete)
		vidasExtraPendientes.add(new Item(600, -2480, 0, 0, "paquete-vidas"));
		
		//este cuenco es especial porque inicia o no el evento final
		cuenco = new Item(500, -2600, 0, 0, "cuenco");
		vidasExtra.add(cuenco);
		
		cargarImagenes();
		cargarTiles();
	}
	
	public void cargarImagenes() {
		imagenes.put("goku", new Image("goku.png"));
		imagenes.put("goku-furioso", new Image("goku-furioso.png"));
		imagenes.put("tilemap", new Image("tilemap.png"));
		imagenes.put("megaman", new Image("megaman.png"));
		imagenes.put("item", new Image("item.png"));
		imagenes.put("creeper", new Image("creeper.png"));
		imagenes.put("zombie", new Image("zombie.png"));
		imagenes.put("oso", new Image("oso.png"));
		imagenes.put("esqueleto", new Image("esqueleto.png"));
		imagenes.put("vida-extra", new Image("vida-extra.png"));
		imagenes.put("paquete-vidas", new Image("paquete-vidas.png"));
		imagenes.put("cuenco", new Image("cuenco.png"));
		imagenes.put("cuenco-final", new Image("cuencoFinal.png"));
		imagenes.put("warden", new Image("Warden.png"));//no encontre imagen del warden, ni modo tuvo que ser un wither
		imagenes.put("shenron", new Image("Shenron.png"));
		imagenes.put("fondo", new Image("fondito.jpeg"));
	}
	
	public void pintar() {
		graficos.drawImage(imagenes.get("fondo"), 0, fondoY, 1000, 500);
		graficos.drawImage(imagenes.get("fondo"), 0, fondoY - 500, 1000, 500);
		graficos.setFill(Color.WHITE);
		graficos.fillRect(0, 0, 1000, 500);
		graficos.setFill(Color.BLACK);
		graficos.fillText("Puntuacion: " + puntuacion, 700, 20);
		graficos.fillText("Vidas: " + jugadorAnimado.getVidas(), 700, 40);
		graficos.fillText("Esferas: " + jugadorAnimado.getEsferas(), 700, 60);
		//jugador.pintar(graficos);
		jugadorAnimado.pintar(graficos);
		///Pintar tiles
		for (int i=0;i<tiles.size();i++)
			tiles.get(i).pintar(graficos);
		
		item.pintar(graficos);
		item2.pintar(graficos);
		//para las balas
		for (int i = 0; i < balas.size(); i++) {
	        balas.get(i).pintar(graficos);
	    }
		//para los enemigos
		for (int i = 0; i < enemigos.size(); i++) {
		    enemigos.get(i).pintar(graficos);
		}
		
		//para pintar las flechas del esqueleto
		for (int i = 0; i < enemigos.size(); i++) {
		    enemigos.get(i).pintar(graficos);
		    enemigos.get(i).pintarBalas(graficos);
		}
		
		//para pintar las esferas
		for (Item es : esferas) {
		    es.pintar(graficos);
		}
		
		//pintar las vidas y el paquete de vidas
		for (Item v : vidasExtra) {
		    v.pintar(graficos);
		}
		
		//si el jefe esta activo pinta sino no
		if (jefeActivo && jefeWarden != null) {
		    graficos.fillText("Vida Warden: " + jefeWarden.getVida(), 400, 20);
		}
		
		if (cuencoFinal != null) {
		    graficos.fillText("CUENCO FINAL ACTIVO", 300, 80);
		}
		
		if (juegoGanado) {
		    graficos.drawImage(
		        imagenes.get("shenron"),
		        200, 50);

		    graficos.setFill(Color.GOLD);
		    graficos.fillText("¡SAL DE AHI SHENRON Y CUMPLE MI DESEO!", 300, 40);
		}
	}
	
	public void cargarTiles() {
		tiles = new ArrayList<Tile>();
		for(int i=0; i<mapa.length; i++) {
			for(int j=0; j<mapa[i].length; j++) {
				if (mapa[i][j]!=0)
					tiles.add(new Tile(mapa[i][j], i*70, j*70, "tilemap",0));
			}
		}
	}
	
	public JugadorAnimado getJugador() {
	    return jugadorAnimado;
	}
	
	public void gestionarEventos() {
		
		
		//Evento cuando se presiona una tecla
		escena.setOnKeyPressed(evento -> {
			teclasPresionadas.add(evento.getCode());
		
			if (evento.getCode() == KeyCode.SPACE) {
		        // crear bala desde el jugador
				int dx = 0;
			    int dy = 0;

			    if (teclasPresionadas.contains(KeyCode.RIGHT)) dx = 1;
			    if (teclasPresionadas.contains(KeyCode.LEFT)) dx = -1;
			    if (teclasPresionadas.contains(KeyCode.UP)) dy = -1;
			    if (teclasPresionadas.contains(KeyCode.DOWN)) dy = 1;

			    // si no presiona dirección, dispara hacia arriba por defecto
			    if (dx == 0 && dy == 0) {
			        dy = -1;
			    }

			    balas.add(new Bala(
			        jugadorAnimado.getX() + 30,
			        jugadorAnimado.getY() + 30,
			        dx,
			        dy
			    ));
		        System.out.println("Disparando balas");
		    }
			
		});
		
		escena.setOnKeyReleased(evento -> {
			teclasPresionadas.remove(evento.getCode());
			
		});
		
	}
	
	public void cicloJuego() {
		long tiempoInicial = System.nanoTime();
		AnimationTimer animationTimer = new AnimationTimer() {
			//Esta rutina simula un ciclo de 60FPS
			@Override
			public void handle(long tiempoActualNanoSegundos) {
				double t = (tiempoActualNanoSegundos - tiempoInicial) / 1000000000.0;
				pintar();
				actualizar(t);
				
			}
			
		};
		animationTimer.start(); //Inicia el ciclo
	}
	
	private void verificarColisionesTiles() {

	    for (Tile tile : tiles) {

	        // solo los tiles sólidos
	        if (!tile.isSolido()) continue;

	        if (jugadorAnimado.obtenerRectangulo().intersects(
	                tile.obtenerRectangulo().getBoundsInLocal()
	        )) {

	            Rectangle jugador = jugadorAnimado.obtenerRectangulo();
	            Rectangle bloque = tile.obtenerRectangulo();

	            // calcular diferencias
	            double dx = (jugador.getX() + jugador.getWidth()/2) - (bloque.getX() + bloque.getWidth()/2);
	            double dy = (jugador.getY() + jugador.getHeight()/2) - (bloque.getY() + bloque.getHeight()/2);

	            double ancho = (jugador.getWidth() + bloque.getWidth()) / 2;
	            double alto = (jugador.getHeight() + bloque.getHeight()) / 2;

	            double overlapX = ancho - Math.abs(dx);
	            double overlapY = alto - Math.abs(dy);

	            // resolver por el eje menor (clave)
	            if (overlapX < overlapY) {
	                if (dx > 0) {
	                    jugadorAnimado.setX(jugadorAnimado.getX() + overlapX);
	                } else {
	                    jugadorAnimado.setX(jugadorAnimado.getX() - overlapX);
	                }
	            } else {
	                if (dy > 0) {
	                    jugadorAnimado.setY(jugadorAnimado.getY() + overlapY);
	                } else {
	                    jugadorAnimado.setY(jugadorAnimado.getY() - overlapY);
	                }
	            }
	        }
	    }
	}
	
	
	public void mostrarPantallaFinal(String mensaje) {
		//modificado para que al morir muestre un mensake que pida el nombre
	    Platform.runLater(() -> {
	    	TextInputDialog dialog = new TextInputDialog();
	        dialog.setTitle("Game Over");
	        dialog.setHeaderText("Causa: " + mensaje);
	        dialog.setContentText("Ingresa tu nombre:");

	        Optional<String> resultado = dialog.showAndWait();

	        String nombre = resultado.orElse("Anonimo");

	        // guardar puntuación
	        Ranking.guardarPuntuacion(nombre, puntuacion);
	    	
	        Alert alert = new Alert(Alert.AlertType.INFORMATION);
	        alert.setTitle("Has perdido");
	        alert.setHeaderText(null);
	        alert.setContentText("Causa de muerte: " + mensaje + "\n Puntuacion: " + puntuacion + "\n\nRANKING DE HONOR" + Ranking.obtenerRankingTexto());
	        alert.showAndWait();

	        System.exit(0);
	    });
	}

	
	public void actualizar(double t) {
		
		fondoY += velocidadFondo;

		if (fondoY >= 500) {
		    fondoY = 0;
		}
		//si el juego termino deja de ejecutarse
		jugadorAnimado.actualizarInvulnerabilidad(t);
		
		
		// ANTES ERA if (juegoTerminado) return;
		//AHORA ES
		if (juegoTerminado && !temporizadorVictoriaActivo) return;
		
		//esto es para los nuevos movimientos es una prueba todavia
		//si me gusta lo dejo sino lo quito y lo dejo como estaba
		derecha = teclasPresionadas.contains(KeyCode.D);
        izquierda = teclasPresionadas.contains(KeyCode.A);
        arriba = teclasPresionadas.contains(KeyCode.W);
        abajo = teclasPresionadas.contains(KeyCode.S);
		
		jugadorAnimado.mover();
		verificarColisionesTiles();
		jugadorAnimado.actualizarAnimacion(t);
		jugadorAnimado.verificarColisiones(item);
		jugadorAnimado.verificarColisiones(item2);
		
		/*para el scroll anterior este parecia mas uno de carreras ajajajaj
		for (Tile tile : tiles) {
			tile.setY(tile.getY() + (int)velocidadScroll);
		}*/

		//Para el scroll y que sea dependiente del jugador
		if (jugadorAnimado.getY() < LIMITE_SCROLL) {

		    double diferencia = LIMITE_SCROLL - jugadorAnimado.getY();

		    jugadorAnimado.setY(LIMITE_SCROLL);

		    for (Tile tile : tiles) {
		        tile.setY(tile.getY() + (int)diferencia);
		    }

		    for (Enemigo enemigo : enemigos) {
		        enemigo.y += diferencia;
		    }

		    for (Enemigo enemigo : enemigosPendientes){
		        enemigo.y += diferencia;
		    }

		    for (Item es : esferasPendientes){
		        es.setY(es.getY() + (int)diferencia);
		    }
		    
		    for (Item es : esferas){
		        es.setY(es.getY() + (int)diferencia);
		    }
		    
		    for (Item v : vidasExtraPendientes){
		        v.setY(v.getY() + (int)diferencia);
		    }
		    
		    for (Item v : vidasExtra) {
		        v.setY(v.getY() + (int)diferencia);
		    }

		}
		
		
		//esto es paraque se activen los enemigos
		for (int i = 0; i < enemigosPendientes.size(); i++) {

		    Enemigo enemigo = enemigosPendientes.get(i);

		    // cuando entra a pantalla
		    if (enemigo.y >= 50) {
		        enemigos.add(enemigo);
		        enemigosPendientes.remove(i);
		        i--;
		    }
		}
		
		//para el spawn de las esferas
		 for (int i = 0; i < esferasPendientes.size(); i++) {
		        Item es = esferasPendientes.get(i);

		        if (es.getY() >= 0) {
		            esferas.add(es);
		            esferasPendientes.remove(i);
		            i--;
		        }
		    }
		 
		 //para el spawn de las vidas
		for (int i = 0; i < vidasExtraPendientes.size(); i++) {
			 Item v = vidasExtraPendientes.get(i);

			 if (v.getY() >= 0) {
				 vidasExtra.add(v);
			     vidasExtraPendientes.remove(i);
			     i--;
			    }
		}
		 
		//logica para que aparezca el jefe, se deben cumpli dos condiciones
        //1. tener las 7 esferas regadas en todo el mapa
        //2. tocar el cuenco que aparece despues
		
		
		//esto es para que las balas edl jugador se muevan
		for (int i = 0; i < balas.size(); i++) {
		    Bala bala = balas.get(i);
		    
		    bala.mover();

		    for (int j = 0; j < enemigos.size(); j++) {
		        Enemigo enemigo = enemigos.get(j);

		        if (enemigo.obtenerRectangulo().intersects(
		                new Rectangle(bala.getX(), bala.getY(), 5, 10).getBoundsInLocal()
		        )) {

		            // eliminar ambos cuando se elimina a un enemigo xd
		        	if (enemigo.golpearJefe()) {
		        		boolean eraJefe = enemigo.esJefe();
		        		
		        	    enemigos.remove(j);

		        	    if (eraJefe) {
		        	        puntuacion += PUNTOS_JEFE;
		        	        wardenMuerto = true;
		        	        jefeDerrotado = true;
		        	        
		        	        
		        	    } else if (enemigo.getImagen().equals("esqueleto")) {
		        	        puntuacion += PUNTOS_ESQUELETO;
		        	    } else {
		        	        puntuacion += PUNTOS_ENEMIGO;
		        	    }
		        	}

		        	balas.remove(i);
		        	i--;
		        	break;
		        }
		    }
		}

        // esto las elimina
        balas.removeIf(bala -> bala.fueraDePantalla());
        
        //logica para los enemigos
        //logica para terminar el juego si es herido por un enemigo
        for (int i = 0; i < enemigos.size(); i++) {

            Enemigo enemigo = enemigos.get(i);

            // movimiento para todos menos para el esqueleto
            if (!enemigo.getImagen().equals("esqueleto")) {
                enemigo.moverHaciaJugador(
                    jugadorAnimado.getX(),
                    jugadorAnimado.getY()
                );
            }

            // para que le dispare al jugador
            enemigo.disparar(
                jugadorAnimado.getX(),
                jugadorAnimado.getY(),
                t
            );

            // para que el enemigo pueda eliminar al jugador
            enemigo.actualizarBalas(jugadorAnimado, t);

            //para las colisiones con el jugador, para que pierda :3
            if (!jugadorAnimado.isMuerto() && enemigo.verificarColisionJugador(jugadorAnimado)) {
            	
            	
                String mensaje = enemigo.getMensajeMuerte();
                jugadorAnimado.golpeado(t);

                if (jugadorAnimado.getVidas() <= 0) {
                	jugadorAnimado.setMuerto(true);
                    juegoTerminado = true;
                    mostrarPantallaFinal(enemigo.getMensajeMuerte());
                }
                break;
            }
            
        }
        
      //limpiar los objetos fuera de la vista
        enemigos.removeIf(e -> !e.esJefe() && e.y > 500);
        tiles.removeIf(ti -> ti.getY() > 500);
        esferas.removeIf(e -> e.getY() > 500);
        vidasExtra.removeIf(v -> v.getY() > 500 && (cuencoFinal == null || v != cuencoFinal));

        // generar nuevos scroll
        if (tiles.size() < 100) {

            for (int j = 0; j < 7; j++) {
                tiles.add(new Tile(4, j * 70, -70, "tilemap", 0));
            }
        }
        
     // las colisiones con las esferas
        for (Item es : esferas) {
            if (!es.isCapturado() &&
                jugadorAnimado.obtenerRectangulo().intersects(
                    es.obtenerRectangulo().getBoundsInLocal()
            )) {
                es.setCapturado(true);
                jugadorAnimado.sumarEsfera();
                puntuacion += PUNTOS_ESFERA;
            }
        }
        
        //eventos y idas
        for (Item v : vidasExtra) {

            // COLISIÓN GENERAL
            if (!v.isCapturado() &&
                jugadorAnimado.obtenerRectangulo().intersects(
                    v.obtenerRectangulo().getBoundsInLocal()
            )) {

            	String tipo = v.getIndiceImagen();
            	
                // 1. CUENCO  (ganar el juego)
            	 if (tipo.equals("cuenco")) {

                     v.setCapturado(true);

                     if (jugadorAnimado.getEsferas() >= 7) {
                         puedeInvocarJefe = true;
                         System.out.println("Activaste el Warden");
                     } else {
                         juegoTerminado = true;
                         mostrarPantallaFinal("No recolectaste las 7 esferas");
                     }
                     continue;
                 }
            	 //cuenco ganar
            	 else if (tipo.equals("cuenco-final") ) {
            		 
                     v.setCapturado(true);

                     juegoGanado = true;
                     juegoTerminado = true;

                     tiempoVictoria = t;
                     temporizadorVictoriaActivo = true;

                     System.out.println("SHENRON APARECE");
                     continue;
                 }

                // 3. VIDAS extra que aparecen
                if (tipo.equals("vida-extra")) {
                    v.setCapturado(true);
                    jugadorAnimado.sumarVida();
                    puntuacion += PUNTOS_VIDA;
                    continue;
                }

                //  4. PAQUETE de vidas que aparece antes del jefe
                else if (tipo.equals("paquete-vidas")) {
                    v.setCapturado(true);
                    jugadorAnimado.sumarTresVidas();
                    puntuacion += PUNTOS_PAQUETE;
                    continue;
                }
            }//hasta aqui
        }
        
       
        
        if (puedeInvocarJefe && !jefeActivo) {
        	System.out.println("intento jefe");
            jefeWarden = new Enemigo(
                jugadorAnimado.getX(),
                jugadorAnimado.getY() -350,
                0.8,
                "warden",
                "Has sido destruido por el Warden",
                this,
                true
            );

            enemigos.add(jefeWarden);
            jefeActivo = true;
            
        }
        
        if (jefeDerrotado && cuencoFinal == null) {
        	System.out.println("CREANDO CUENCO FINAL");

            cuencoFinal = new Item(
                (int)jugadorAnimado.getX(),
                (int)jugadorAnimado.getY() - 200,
                0, 0,
                "cuenco-final"
            );

            vidasExtra.add(cuencoFinal);

            wardenMuerto = false;
        }
        
        
     // TEMPORIZADOR PARA QUE SE CIERRE EL JUEGO AL GANAR
        if (temporizadorVictoriaActivo) {
            if (t - tiempoVictoria >= 3) { // ES DE 3 SEC
                temporizadorVictoriaActivo = false;
                juegoTerminado = true;
                mostrarPantallaFinal("Has invocado a Shenron");
            }
        }
        
	}
//fin de actualizar
	
	
}
