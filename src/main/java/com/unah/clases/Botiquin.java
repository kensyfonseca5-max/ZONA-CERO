package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Botiquin extends Item {
    public Botiquin(int x, int y) {
        super(x, y, 18, 18, "item");
    }

    @Override
    public void aplicarEfecto(JugadorAnimado jugador) {
        jugador.recuperarVida();
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (isCapturado()) return;
        var cuerpo = obtenerRectangulo();
        double x = cuerpo.getX(), y = cuerpo.getY();
        graficos.setFill(Color.WHITESMOKE);
        graficos.fillRoundRect(x, y, 18, 18, 4, 4);
        graficos.setFill(Color.CRIMSON);
        graficos.fillRect(x + 7, y + 3, 4, 12);
        graficos.fillRect(x + 3, y + 7, 12, 4);
    }
}
