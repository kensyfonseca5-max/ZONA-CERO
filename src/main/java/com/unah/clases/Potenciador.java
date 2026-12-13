package com.unah.clases;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class Potenciador extends Item {
    private static final Font ICONO = Font.font("Bahnschrift", FontWeight.BOLD, 14);
    private final Poder poder;

    public Potenciador(int x, int y, Poder poder) {
        super(x, y, 18, 18, "item");
        this.poder = poder;
    }

    @Override
    public void aplicarEfecto(JugadorAnimado jugador) {
        jugador.activarPoder(poder);
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (isCapturado()) return;
        var cuerpo = obtenerRectangulo();
        double cx = cuerpo.getX() + cuerpo.getWidth() / 2;
        double cy = cuerpo.getY() + cuerpo.getHeight() / 2;
        graficos.save();
        graficos.setFill(poder.color.deriveColor(0, 1, 1, 0.28));
        graficos.fillOval(cx - 14, cy - 14, 28, 28);
        graficos.setFill(poder.color);
        graficos.fillRoundRect(cx - 10, cy - 10, 20, 20, 5, 5);
        graficos.setFont(ICONO);
        graficos.setTextAlign(TextAlignment.CENTER);
        graficos.setTextBaseline(VPos.CENTER);
        graficos.setFill(Color.web("#111d23"));
        graficos.fillText(poder.simbolo, cx, cy + 0.5);
        graficos.restore();
    }
}
