package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class ZombieComun extends Enemigo {

    public ZombieComun(double x, double y) {
        super(x, y, 1.2, 1, 100, 40, 40);
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        pintarSprite(graficos, 0, 0);
    }
}