package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class ZombieMutante extends Enemigo {

    public ZombieMutante(double x, double y) {
        super(x, y, 0.6, 3, 300, 60, 60);
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        pintarSprite(graficos, 0.65, 0.3);
    }
}