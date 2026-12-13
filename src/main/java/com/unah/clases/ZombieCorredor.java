package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class ZombieCorredor extends Enemigo {

    public ZombieCorredor(double x, double y) {
        super(x, y, 2.2, 1, 150, 30, 30);
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        pintarSprite(graficos, -0.35, 0.2);
    }
}