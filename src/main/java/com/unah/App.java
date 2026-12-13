package com.unah;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.HashMap;
import com.unah.clases.Enemigo;
import com.unah.clases.ZombieComun;
import com.unah.clases.ZombieCorredor;
import com.unah.clases.ZombieMutante;
import com.unah.clases.Bala;
import com.unah.clases.Botiquin;
import com.unah.clases.Poder;
import com.unah.clases.Potenciador;
import com.unah.clases.Item;
import com.unah.clases.JugadorAnimado;
import com.unah.clases.Tile;
import com.unah.clases.Pantallas;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Point2D;
import javafx.scene.layout.StackPane;
import java.util.Random;

public class App extends Application{
public static final int ANCHO = 600;
public static final int ALTO = 800;

	private Scene escena;
	private Group root;
	private Canvas canvas;
	private GraphicsContext graficos;
    private Pantallas pantallas;
	//private Jugador jugador;
	private JugadorAnimado jugadorAnimado;
	public static boolean derecha=false;
	public static boolean izquierda=false;
	public static boolean arriba=false;
	public static boolean abajo=false;
	public static HashMap<String, Image> imagenes; //Shift+Ctrl+O
	private Item item;
	private Item item2;
    private final ArrayList<Potenciador> potenciadores = new ArrayList<>();
	//private ArrayList<Image> imagenes;
	private ArrayList<Tile> tiles;
	private ArrayList<Bala> balas;
	private ArrayList<Enemigo> enemigos;
	private boolean disparando = false;
    private double ultimoDisparo = Double.NEGATIVE_INFINITY;
	private double desplazamiento = 0;
	private final int TAMANO_TILE = 70;
	
	private int[][] mapa = new int[60][8];
private Random aleatorio = new Random();
private double siguienteOleada = 250;
private int numeroOleada;
private static final int[][] FORMACIONES = {
    {0, 1, 2, 3, 4, 5},
    {1, 0, 3, 2, 5, 4},
    {0, 2, 1, 4, 3, 5},
    {1, 3, 0, 5, 2, 4}
};
private int siguienteFilaObstaculos;

private int nivelEn(double avance) {
    return Math.min(4, 1 + (int)(avance / 850));
}
private String estado = "MENU";
private final com.unah.clases.Clasificacion clasificacion = new com.unah.clases.Clasificacion();

private void reiniciar() {
    derecha = izquierda = arriba = abajo = disparando = false;
    desplazamiento = 0;
    siguienteOleada = 250;
    numeroOleada = 0;
    ultimoDisparo = Double.NEGATIVE_INFINITY;
    jugadorAnimado = new JugadorAnimado(270,550,"superviviente",3,"descanso");
    jugadorAnimado.actualizarAnimacion(0);
    generarMapa(); cargarTiles();
    balas.clear(); enemigos.clear();
    enemigos.add(new ZombieComun(150,100));
    enemigos.add(new ZombieCorredor(270,100));
    enemigos.add(new ZombieMutante(400,100));
    enemigos.add(new ZombieComun(455,55));
    item = new Item(110,200,18,18,"item");
    item2 = new Botiquin(450,-1500);
    potenciadores.clear();
    potenciadores.add(new Potenciador(466, 150, Poder.IMPULSO));
    potenciadores.add(new Potenciador(111, -420, Poder.RAFAGA));
    potenciadores.add(new Potenciador(466, -1050, Poder.MUNICION));
    potenciadores.add(new Potenciador(111, -1750, Poder.RAFAGA));
    potenciadores.add(new Potenciador(466, -2420, Poder.MUNICION));
    estado = "JUGANDO";
}

private void terminar(String resultado) {
    estado = resultado;
    derecha = izquierda = arriba = abajo = disparando = false;
    clasificacion.guardar("Superviviente", jugadorAnimado.getPuntuacion());
}

	public static void main(String[] args) {
		launch(args);
	}

	@Override
public void start(Stage ventana) throws Exception {

    inicializarComponentes();

    graficos = canvas.getGraphicsContext2D();
    pantallas = new Pantallas(graficos, imagenes.get("fondo-menu"));
    root.getChildren().add(canvas);

    Rectangle2D pantalla =
        Screen.getPrimary().getVisualBounds();

    double escala = Math.min(
        1.0,
        Math.min(
            (pantalla.getWidth() - 40) / ANCHO,
            (pantalla.getHeight() - 80) / ALTO
        )
    );

    root.setScaleX(escala);
    root.setScaleY(escala);

    StackPane contenedor = new StackPane(root);

    escena = new Scene(
        contenedor,
        ANCHO * escala,
        ALTO * escala
    );

    ventana.setScene(escena);
    ventana.setTitle("Zona Cero");
    ventana.setResizable(false);

    gestionarEventos();

    ventana.focusedProperty().addListener((obs,antes,ahora) -> {
        if (!ahora) derecha=izquierda=arriba=abajo=disparando=false;
    });
    ventana.show();
    ventana.centerOnScreen();

    cicloJuego();
}
	
	public void inicializarComponentes() {
		//jugador = new Jugador(-50,400,"goku",1);
		jugadorAnimado = new JugadorAnimado(270,550,"superviviente",3, "descanso");
		root = new Group();
		escena = new Scene(root,ANCHO,ALTO);
		canvas  = new Canvas(ANCHO,ALTO);
		imagenes = new HashMap<String,Image>();
		item = new Item(100,200,0,0,"item");
		item2 = new Item(200,200,0,0,"item");
		cargarImagenes();
		generarMapa();
		cargarTiles();
		balas = new ArrayList<Bala>();
		enemigos = new ArrayList<Enemigo>();

	enemigos.add(new ZombieComun(150, 100));
	enemigos.add(new ZombieCorredor(270, 100));
	enemigos.add(new ZombieMutante(400, 100));
	}
	
    public void cargarImagenes() {
        String[] kenney = {"superviviente", "superviviente_descanso", "zombi", "zombi_ataque",
            "suelo", "linea", "muro", "bala", "suministro", "escombros", "grieta"};
        for (String nombre : kenney) cargarImagen(nombre, "kenney", 0, 0);

        cargarImagen("fondo-menu", "zona-cero", ANCHO, ALTO);
        for (String nombre : new String[]{"alambre", "toxico", "electrico"})
            cargarImagen(nombre, "zona-cero", 140, 140);

        imagenes.put("item", imagenes.get("suministro"));
    }

    private void cargarImagen(String nombre, String carpeta, int ancho, int alto) {
        java.net.URL recurso = getClass().getResource("sprites/" + carpeta + "/" + nombre + ".png");
        if (recurso == null) throw new IllegalStateException("Falta el sprite: " + nombre);
        Image imagen = new Image(recurso.toExternalForm(), ancho, alto, true, true);
        if (imagen.isError()) throw new IllegalStateException("Sprite invalido: " + nombre, imagen.getException());
        imagenes.put(nombre, imagen);
    }

	public void pintar() {
    if (!estado.equals("JUGANDO")) {
        pantallas.pintar(estado, jugadorAnimado.getPuntuacion(), nivelEn(desplazamiento),
            (int) desplazamiento, clasificacion);
        return;
    }

    // Dibujar el fondo
    graficos.setFill(Color.web("#30343B"));
    graficos.fillRect(0, 0, ANCHO, ALTO);

    // Decoracion sin colisiones, ligada a la cuadricula del mapa.
    int primeraFila = Math.max(0, (int)((3400 - desplazamiento) / TAMANO_TILE));
    int ultimaFila = Math.min(59, primeraFila + 12);
    for (int fila = primeraFila; fila <= ultimaFila; fila++) {
        double y = fila * TAMANO_TILE - 3400 + desplazamiento;
        for (int columna = 1; columna <= 6; columna++)
            graficos.drawImage(imagenes.get("suelo"),20 + columna * 70,y,70,70);
        if (fila % 2 == 0) graficos.drawImage(imagenes.get("linea"),265,y,70,70);
        if (fila % 7 == 0) graficos.drawImage(imagenes.get("escombros"),100,y+20,35,35);
        if (fila % 9 == 0) graficos.drawImage(imagenes.get("grieta"),455,y+15,30,35);
    }
    // Dibujar los tiles
    for (int i = 0; i < tiles.size(); i++) {
        tiles.get(i).pintar(graficos, desplazamiento);
    }

    // Dibujar los items
    item.pintar(graficos);
    item2.pintar(graficos);
    for (Potenciador potenciador : potenciadores) potenciador.pintar(graficos);

    // Dibujar los enemigos
    for (int i = 0; i < enemigos.size(); i++) {
        enemigos.get(i).pintar(graficos);
    }

    double evacuacionY = -3400 + desplazamiento;
    graficos.setFill(Color.web("#235744"));
    graficos.fillRect(90,evacuacionY+45,420,65);
    graficos.setFill(Color.WHITE);
    graficos.fillText("EVACUACION",220,evacuacionY+80);
    // Dibujar el jugador
    jugadorAnimado.pintar(graficos);

    // Dibujar las balas
    for (int i = 0; i < balas.size(); i++) {
        balas.get(i).pintar(graficos);
    }

    // Barra superior
    graficos.setFill(Color.web("#15181D"));
    graficos.fillRect(0, 0, ANCHO, 45);

    // Puntuacion
    graficos.setFont(new Font(18));
    graficos.setFill(Color.WHITE);

    graficos.fillText(
        "Puntos: " + jugadorAnimado.getPuntuacion(),
        20, 29
    );

    graficos.fillText("Nivel " + nivelEn(desplazamiento) + "  |  Avance: " + (int)desplazamiento, 155, 29);
    // Vidas
    graficos.fillText("Vidas:", ANCHO - 160, 29);

    for (int i = 0; i < 3; i++) {

        if (i < jugadorAnimado.getVidas()) {
            graficos.setFill(Color.RED);
        } else {
            graficos.setFill(Color.GRAY);
        }

        graficos.fillOval(
            ANCHO - 100 + i * 30,
            13, 20, 20
        );
    }

    Poder activo = jugadorAnimado.getPoderActivo();
    if (activo != null) {
        graficos.setFill(Color.web("#10191de8"));
        graficos.fillRect(0, 45, ANCHO, 30);
        graficos.setFont(Font.font(15));
        graficos.setFill(activo.color);
        int segundos = (int) Math.ceil(jugadorAnimado.getSegundosDePoder());
        graficos.fillText(activo.nombre + "  |  " + segundos + " s", 20, 66);
        int aumento = (int) Math.round(activo.velocidadEnemigaExtra * 100);
        graficos.fillText("Horda +" + aumento + "% velocidad  |  +" + activo.refuerzos + " por oleada", 250, 66);
    }

}

public void generarMapa() {

    mapa = new int[60][8];

    for (int i = 0; i < mapa.length; i++) {

        // Bloques laterales
        mapa[i][0] = 1;
        mapa[i][7] = 1;

        // Obstaculos aleatorios
        if (i > 2 && i < mapa.length - 5) {

            if (i % 4 == 0) {

                int columna = aleatorio.nextInt(4) + 2;

                mapa[i][columna] = 2;
            }
        }
    }
}
	public void cargarTiles() {

    tiles = new ArrayList<Tile>();

    int altoMapa = mapa.length * TAMANO_TILE;
    int margenX = (ANCHO - mapa[0].length * TAMANO_TILE) / 2;

    for (int i = 0; i < mapa.length; i++) {

        for (int j = 0; j < mapa[i].length; j++) {

            if (mapa[i][j] == 1) {

                tiles.add(new Tile(
                    mapa[i][j],
                    j * TAMANO_TILE + margenX,
                    i * TAMANO_TILE - altoMapa + ALTO,
                    "tilemap",
                    0
                ));
            }
        }
    }
    siguienteFilaObstaculos = mapa.length - 1;
    actualizarObstaculos();

}
	
private void actualizarObstaculos() {
    // Activar filas antes de que entren en pantalla, incluso donde nacen las oleadas.
    while (siguienteFilaObstaculos >= 0) {
        int fila = siguienteFilaObstaculos;
        int y = fila * TAMANO_TILE - 3400;
        if (y + desplazamiento < -3 * TAMANO_TILE - 80) break;
        for (int columna = 2; columna <= 5; columna++) {
            if (mapa[fila][columna] == 2)
                tiles.add(new Tile(2,20 + columna * TAMANO_TILE,y,"tilemap",0));
        }
        siguienteFilaObstaculos--;
    }
    tiles.removeIf(tile -> tile.esObstaculo() && tile.getY() + desplazamiento > ALTO);
}

	public void gestionarEventos() {
		//Evento cuando se presiona una tecla
		escena.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent evento) {
					if (evento.getCode() == javafx.scene.input.KeyCode.ENTER && !estado.equals("JUGANDO")) { reiniciar(); return; }
                    if (evento.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                        estado="MENU";
                        derecha=izquierda=arriba=abajo=disparando=false;
                        return;
                    }
                    if (!estado.equals("JUGANDO")) {
                        if (evento.getCode() == javafx.scene.input.KeyCode.C) estado="CLASIFICACION";
                        return;
                    }
					switch (evento.getCode().toString()) {
						case "RIGHT": //derecha
							derecha=true;
							break;
						case "LEFT": //derecha
							izquierda=true;
						break;
						case "UP":
							arriba=true;
							break;
						case "DOWN":
							abajo=true;
							break;
						case "SPACE":
							if (!disparando) {
        						disparar();
        						disparando = true;
   								 }
							//jugador.setVelocidad(10);
							//jugador.setIndiceImagen("goku-furioso");
							break;
					}
			}			
		});
		
		escena.setOnKeyReleased(new EventHandler<KeyEvent>() {

			@Override
			public void handle(KeyEvent evento) {
				//Aqui tengo que poner el codigo para identificar cuando se soltó una tecla
				switch (evento.getCode().toString()) {
				case "RIGHT": //derecha
					derecha=false;
					break;
				case "LEFT": //derecha
					izquierda=false;
				break;
				case "UP":
					arriba=false;
					break;
				case "DOWN":
					abajo=false;
					break;
				case "SPACE":
					 disparando = false;
					//jugador.setVelocidad(1);
					//jugador.setIndiceImagen("goku");
					break;
			}
				
			}
			
		});
		
	}
	
	public void cicloJuego() {
		long tiempoInicial = System.nanoTime();
		AnimationTimer animationTimer = new AnimationTimer() {
			//Esta rutina simula un ciclo de 60FPS
			@Override
			public void handle(long tiempoActualNanoSegundos) {
				double t = (tiempoActualNanoSegundos - tiempoInicial) / 1000000000.0;
				actualizar(t);
				pintar();
				
				
			}
			
		};
		animationTimer.start(); //Inicia el ciclo
	}
public void generarEnemigos() {
    while (desplazamiento >= siguienteOleada) {
        int nivel = nivelEn(siguienteOleada);
        Poder activo = jugadorAnimado.getPoderActivo();
        int extra = activo == null ? 0 : activo.refuerzos;
        int[] formacion = FORMACIONES[numeroOleada % FORMACIONES.length];
        for (int i = 0; i < nivel + 3 + extra; i++) {
            int puesto = formacion[i % formacion.length] + i / formacion.length * formacion.length;
            colocarEnOleada(crearZombi(i), nivel, puesto);
        }
        numeroOleada++;
        siguienteOleada += 220 - 25 * (nivel - 1);
    }
}

private Enemigo crearZombi(int indice) {
    return switch (indice % 3) {
        case 0 -> new ZombieComun(0, 0);
        case 1 -> new ZombieCorredor(0, 0);
        default -> new ZombieMutante(0, 0);
    };
}

private void recogerPotenciadores() {
    for (Potenciador potenciador : potenciadores) {
        if (potenciador.isCapturado()) continue;
        jugadorAnimado.verificarColisiones(potenciador);
        if (potenciador.isCapturado()) {
            Poder activo = jugadorAnimado.getPoderActivo();
            for (int i = 0; i < activo.refuerzos; i++)
                colocarEnOleada(crearZombi(i), nivelEn(desplazamiento), i);
        }
    }
}

private void colocarEnOleada(Enemigo enemigo, int nivel, int puesto) {
    enemigo.aplicarDificultad(nivel);
    ubicarPorDelante(enemigo, puesto);
    enemigos.add(enemigo);
}

private void ubicarPorDelante(Enemigo enemigo, int puesto) {
    var cuerpo = enemigo.obtenerRectangulo();
    double ancho = cuerpo.getWidth();
    double alto = cuerpo.getHeight();
    // Puestos pares por la izquierda e impares por la derecha, en corredores libres.
    int columna = puesto % 2 == 0 ? 1 : 6;
    double x = 20 + columna * TAMANO_TILE + (TAMANO_TILE - ancho) / 2;
    double y = -alto - 10 - (puesto / 2) * TAMANO_TILE;
    // Cuando coinciden oleadas, conservar el corredor y buscar el siguiente hueco.
    while (puestoOcupado(new Rectangle2D(x, y, ancho, alto))) y -= TAMANO_TILE;
    enemigo.ubicar(x, y);
}

private boolean puestoOcupado(Rectangle2D puesto) {
    for (Enemigo enemigo : enemigos) {
        var cuerpo = enemigo.obtenerRectangulo();
        if (puesto.intersects(cuerpo.getX(), cuerpo.getY(), cuerpo.getWidth(), cuerpo.getHeight()))
            return true;
    }
    return false;
}

	public void actualizarCamara() {

    double limite = ALTO / 2.0;

    double maximoDesplazamiento =
        Math.max(0, mapa.length * TAMANO_TILE - ALTO);

    if (jugadorAnimado.getY() < limite && App.arriba) {

        double avance = limite - jugadorAnimado.getY();

        double disponible =
            maximoDesplazamiento - desplazamiento;

        double movimiento = Math.min(avance, disponible);

        if (movimiento > 0) {
            desplazamiento += movimiento;
            actualizarObstaculos();
            for (Enemigo enemigo : enemigos) enemigo.desplazar(movimiento);
            for (Bala bala : balas) bala.desplazar(movimiento);
            item.desplazar(movimiento);
            item2.desplazar(movimiento);
            for (Potenciador potenciador : potenciadores) potenciador.desplazar(movimiento);

            jugadorAnimado.setY(
                jugadorAnimado.getY() + movimiento
            );
        }
    }
}
public void verificarColisionesBalas() {

    for (int i = balas.size() - 1; i >= 0; i--) {

        Bala bala = balas.get(i);

        for (int j = enemigos.size() - 1; j >= 0; j--) {

            Enemigo enemigo = enemigos.get(j);

            if (bala.obtenerRectangulo().intersects(
                enemigo.obtenerRectangulo().getBoundsInLocal())) {

                enemigo.recibirDanio(bala.getDanio());

                balas.remove(i);

                if (enemigo.estaMuerto()) {

                    jugadorAnimado.sumarPuntos(
                        enemigo.getPuntos()
                    );

                    enemigos.remove(j);
                }

                break;
            }
        }
    }
}
private boolean resolverContacto(Enemigo enemigo, double t) {
    if (!jugadorAnimado.obtenerRectangulo().intersects(enemigo.obtenerRectangulo().getBoundsInLocal()))
        return true;

    jugadorAnimado.recibirDanio(t);
    return enemigo.retroceder(jugadorAnimado, tiles, desplazamiento, t);
}

public boolean colisionConObstaculo() {
    return tileEnContacto() != null;
}

private Tile tileEnContacto() {
    var cuerpo = jugadorAnimado.obtenerRectangulo();
    for (Tile tile : tiles) {
        if (cuerpo.intersects(tile.obtenerRectangulo(desplazamiento).getBoundsInLocal()))
            return tile;
    }
    return null;
}
private Point2D centroJugador() {
    var cuerpo = jugadorAnimado.obtenerRectangulo();
    return new Point2D(cuerpo.getX() + cuerpo.getWidth() / 2,
        cuerpo.getY() + cuerpo.getHeight() / 2);
}

private Point2D direccionDeDisparo(Point2D origen) {
    if (abajo) return new Point2D(0, 60);

    Point2D direccion = new Point2D(jugadorAnimado.ladoDelDisparo() * 60, -60);
    double mejorDistancia = Double.POSITIVE_INFINITY;
    for (Enemigo enemigo : enemigos) {
        var cuerpo = enemigo.obtenerRectangulo();
        double x = cuerpo.getX() + cuerpo.getWidth() / 2;
        double y = cuerpo.getY() + cuerpo.getHeight() / 2;
        if (enemigo.estaMuerto() || y < (jugadorAnimado.getPoderActivo() == null ? 45 : 75) || y >= ALTO) continue;
        Point2D haciaEnemigo = new Point2D(x, y).subtract(origen);
        double distancia = haciaEnemigo.magnitude();
        if (distancia == 0 || distancia >= mejorDistancia) continue;
        boolean bloqueado = tiles.stream().anyMatch(tile -> tile.intercepta(
            origen.getX() - Bala.ANCHO / 2.0, origen.getY() - Bala.ALTO / 2.0,
            x - Bala.ANCHO / 2.0, y - Bala.ALTO / 2.0, Bala.ANCHO, Bala.ALTO, desplazamiento));
        if (!bloqueado) {
            mejorDistancia = distancia;
            direccion = haciaEnemigo;
        }
    }
    return direccion;
}

public void disparar() {
    if (!estado.equals("JUGANDO") || jugadorAnimado.estaMuerto()) return;
    Poder activo = jugadorAnimado.getPoderActivo();
    double t = jugadorAnimado.getTiempoDeJuego();
    if (activo != null && t - ultimoDisparo < activo.intervaloAutomatico) return;
    ultimoDisparo = t;

    Point2D origen = centroJugador();
    Point2D direccion = direccionDeDisparo(origen);
    jugadorAnimado.apuntar(direccion.getX(), direccion.getY());
    // Un enemigo cercano debe quedar por delante del proyectil al salir del arma.
    double distanciaSalida = Math.min(30, direccion.magnitude() / 2);
    Point2D salida = origen.add(direccion.normalize().multiply(distanciaSalida));
    balas.add(new Bala(salida.getX() - Bala.ANCHO / 2.0, salida.getY() - Bala.ALTO / 2.0,
        direccion.getX(), direccion.getY(), activo == null ? 1 : activo.danio));
}

public void moverJugador(double t) {

    double xAnterior = jugadorAnimado.getX();
    double yAnterior = jugadorAnimado.getY();

    jugadorAnimado.mover();

    double yNueva = jugadorAnimado.getY();

    // Comprobar movimiento horizontal
    jugadorAnimado.setY(yAnterior);

    Tile horizontal = tileEnContacto();
    if (horizontal != null) {
        jugadorAnimado.setX(xAnterior);
    }

    // Comprobar movimiento vertical
    jugadorAnimado.setY(yNueva);

    Tile vertical = tileEnContacto();
    if (vertical != null) {
        jugadorAnimado.setY(yAnterior);
    }
    if ((horizontal != null && horizontal.esObstaculo()) || (vertical != null && vertical.esObstaculo()))
        jugadorAnimado.recibirDanio(t);
}
public void verificarColisionesObstaculos() {

    for (int i = balas.size() - 1; i >= 0; i--) {

        Bala bala = balas.get(i);

        for (int j = 0; j < tiles.size(); j++) {

            Tile tile = tiles.get(j);

            if (bala.obtenerRectangulo().intersects(
                tile.obtenerRectangulo(desplazamiento)
                    .getBoundsInLocal())) {

                balas.remove(i);
                break;
            }
        }
    }
}
	public void actualizar(double t) {

    if (!estado.equals("JUGANDO")) return;
    // Detener el juego si el jugador muere
    if (jugadorAnimado.estaMuerto()) {
        return;
    }

    // Actualizar el jugador
    jugadorAnimado.actualizarAnimacion(t);
    double jugadorXAnterior = jugadorAnimado.getX();
    double jugadorYAnterior = jugadorAnimado.getY();
    moverJugador(t);
    for (Enemigo enemigo : enemigos) {
        if (!resolverContacto(enemigo, t)) {
            jugadorAnimado.setX(jugadorXAnterior);
            jugadorAnimado.setY(jugadorYAnterior);
            break;
        }
    }
    if (jugadorAnimado.estaMuerto()) {
        terminar("DERROTA");
        return;
    }

    // Actualizar la camara
    actualizarCamara();
    jugadorAnimado.verificarColisiones(item);
    jugadorAnimado.verificarColisiones(item2);
    recogerPotenciadores();
    generarEnemigos();

    Poder activo = jugadorAnimado.getPoderActivo();
    double velocidadExtra = activo == null ? 0 : activo.velocidadEnemigaExtra;
    for (Enemigo enemigo : enemigos) {
        enemigo.aplicarAlerta(velocidadExtra);
        if (enemigo.puedePerseguir(t)) {
            var origen = enemigo.obtenerRectangulo();
            enemigo.mover(jugadorAnimado, tiles, desplazamiento);
            // Si el entorno no deja espacio para retroceder, cancelar el paso de contacto.
            if (!resolverContacto(enemigo, t)) enemigo.ubicar(origen.getX(), origen.getY());
        }
    }
    Point2D direccion = direccionDeDisparo(centroJugador());
    jugadorAnimado.apuntar(direccion.getX(), direccion.getY());

    if (disparando && activo != null && activo.intervaloAutomatico > 0) disparar();

    // Actualizar las balas
    for (int i = balas.size() - 1; i >= 0; i--) {

        balas.get(i).mover();

        if (balas.get(i).fueraPantalla()) {
            balas.remove(i);
        }
    }

    // Colisiones entre balas y obstaculos
verificarColisionesObstaculos();

// Colisiones entre balas y enemigos
verificarColisionesBalas();

if (jugadorAnimado.estaMuerto()) terminar("DERROTA");
else if (desplazamiento >= 3400 && jugadorAnimado.getY() < 110) {
    jugadorAnimado.sumarPuntos(1000);
    terminar("VICTORIA");
}
}

}
