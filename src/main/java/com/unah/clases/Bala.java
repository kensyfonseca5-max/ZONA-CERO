package com.unah.clases;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
public class Bala {
    public static final int ANCHO = 10;
    public static final int ALTO = 24;
    private static final double VELOCIDAD = 8;
    private double x;
    private double y;
    private final double pasoX;
    private final double pasoY;
    private final int danio;

    public Bala(double x, double y) {
        this(x, y, 0, -1);
    }

    public Bala(double x, double y, double dx, double dy) {
        this(x, y, dx, dy, 1);
    }

    public Bala(double x, double y, double dx, double dy, int danio) {
        this.danio = danio;
        this.x = x;
        this.y = y;
        double longitud = Math.hypot(dx, dy);
        pasoX = longitud == 0 ? 0 : VELOCIDAD * dx / longitud;
        pasoY = longitud == 0 ? -VELOCIDAD : VELOCIDAD * dy / longitud;
    }

    public int getDanio() { return danio; }

    public void desplazar(double avance) { y += avance; }

    public void mover() {
        x += pasoX;
        y += pasoY;
    }

    public void pintar(GraphicsContext graficos) {
        // Alto contraste y nucleo luminoso: visible sobre el asfalto oscuro.
        graficos.save();
        graficos.translate(x + ANCHO / 2.0, y + ALTO / 2.0);
        graficos.rotate(Math.toDegrees(Math.atan2(pasoX, -pasoY)));
        graficos.setFill(danio > 1 ? Color.CORAL : Color.ORANGE);
        graficos.fillRoundRect(-ANCHO / 2.0, -ALTO / 2.0, ANCHO, ALTO, 6, 6);
        graficos.setFill(Color.LIGHTYELLOW);
        graficos.fillRoundRect(-ANCHO / 2.0 + 2, -ALTO / 2.0 + 1, ANCHO - 4, ALTO - 4, 4, 4);
        graficos.restore();
    }

    public boolean fueraPantalla() {
        return y + ALTO < 0 || y > com.unah.App.ALTO || x + ALTO < 0 || x - ALTO > com.unah.App.ANCHO;
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ANCHO, ALTO);
    }
}


