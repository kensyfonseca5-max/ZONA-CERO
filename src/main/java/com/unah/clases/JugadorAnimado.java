package com.unah.clases;

import java.util.HashMap;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class JugadorAnimado {
	private double x;
	private double y;
	private String indiceImagen;
	private int velocidad;
	private HashMap<String, Animacion> animaciones;
	private String animacionActual;
	private int puntuacion = 0;
	private int vidas = 3;
	private double ultimoDanio = -2;
	
	//Coordenadas para el fragmento de la imagen a pintar
	private int xImagen;
	private int yImagen;
	private int anchoImagen;
	private int altoImagen;
    private double tiempoAnimacion;
    private double anguloArma = -90;
    private Poder poder;
    private double poderHasta;

    public void activarPoder(Poder nuevo) {
        poder = nuevo;
        poderHasta = tiempoAnimacion + Poder.DURACION;
    }

    public Poder getPoderActivo() {
        return tiempoAnimacion < poderHasta ? poder : null;
    }

    public double getSegundosDePoder() {
        return Math.max(0, poderHasta - tiempoAnimacion);
    }

    public double getTiempoDeJuego() {
        return tiempoAnimacion;
    }
    public void recuperarVida() { vidas = Math.min(3, vidas + 1); }
	
	public JugadorAnimado(int x, int y, String indiceImagen, int velocidad, String animacionActual) {
		super();
		this.x = x;
		this.y = y;
		this.indiceImagen = indiceImagen;
		this.velocidad = velocidad;
		this.animacionActual = animacionActual;
		inicializarAnimaciones();
	}
	
	public int getVelocidad() {
		return velocidad;
	}
	public void setVelocidad(int velocidad) {
		this.velocidad = velocidad;
	}
	public double getX() {
		return x;
	}
	public void setX(double x) {
		this.x = x;
	}
	public double getY() {
		return y;
	}
	public void setY(double y) {
		this.y = y;
	}
	public String getIndiceImagen() {
		return indiceImagen;
	}
	public void setIndiceImagen(String indiceImagen) {
		this.indiceImagen = indiceImagen;
	}
	public int getPuntuacion() {
    return puntuacion;
}
	public void sumarPuntos(int puntos) {
    this.puntuacion += puntos;
}

public int getVidas() {
    return vidas;
}

public void recibirDanio(double t) {

    if (vidas > 0 && t - ultimoDanio >= 2) {
        vidas--;
        ultimoDanio = t;
    }
}

public boolean estaMuerto() {
    return vidas <= 0;
}
	//Obtener las coordenas del fragmento de la imagen a pintar
	public void actualizarAnimacion(double t) {
        tiempoAnimacion=t;
		Rectangle coordenadasActuales = this.animaciones.get(animacionActual).calcularFrame(t);
		this.xImagen = (int)coordenadasActuales.getX();
		this.yImagen = (int)coordenadasActuales.getY();
		this.anchoImagen = (int)coordenadasActuales.getWidth();
		this.altoImagen = (int)coordenadasActuales.getHeight();
	}
	
	public void mover(){
		 double dx = 0;
    	double dy = 0;

    if (App.derecha)
        dx++;

    if (App.izquierda)
        dx--;

    if (App.arriba)
        dy--;

    if (App.abajo)
        dy++;

    if (dx != 0 || dy != 0) {

        double distancia = Math.sqrt(dx * dx + dy * dy);

        Poder activo = getPoderActivo();
        double paso = velocidad * (activo == null ? 1 : activo.velocidadJugador);
        this.x += (dx / distancia) * paso;
        this.y += (dy / distancia) * paso;

        animacionActual = "correr";

    } else {

        animacionActual = "descanso";
    }

    // Limites horizontales
    if (this.x < 0)
        this.x = 0;

    if (this.x > App.ANCHO - 40)
        this.x = App.ANCHO - 40;

    // Limites verticales
    if (this.y < 0)
        this.y = 0;

    if (this.y > App.ALTO - 48)
        this.y = App.ALTO - 48;
}
	
    public void pintar(GraphicsContext graficos) {
        boolean caminando = animacionActual.equals("correr");
        double balanceo = caminando ? Math.sin(tiempoAnimacion * 18) * 2 : 0;
        graficos.save();
        if (tiempoAnimacion - ultimoDanio < 2 && ((int)(tiempoAnimacion * 10)) % 2 == 0)
            graficos.setGlobalAlpha(0.45);
        graficos.translate(x + 20, y + 24);
        graficos.rotate(anguloArma + balanceo);
        graficos.drawImage(App.imagenes.get(caminando ? "superviviente" : "superviviente_descanso"), -24, -20, 48, 40);
        graficos.restore();
    }

    public void apuntar(double dx, double dy) {
        anguloArma = Math.toDegrees(Math.atan2(dy, dx));
    }

    public int ladoDelDisparo() {
        return Boolean.compare(App.derecha, App.izquierda);
    }

	public Rectangle obtenerRectangulo() {
		return new Rectangle(this.x, this.y, 40, 48);
	}
	
    public void inicializarAnimaciones() {
        animaciones = new HashMap<String, Animacion>();
        Rectangle[] pasos = {new Rectangle(0,0,40,48), new Rectangle(0,0,40,48)};
        animaciones.put("correr", new Animacion("correr", pasos, 0.12));
        animaciones.put("descanso", new Animacion("descanso", new Rectangle[]{new Rectangle(0,0,40,48)}, 0.2));
    }

    public void verificarColisiones(Item item) {
        if (!item.isCapturado() && obtenerRectangulo().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
            item.aplicarEfecto(this);
            item.setCapturado(true);
        }
    }
}
