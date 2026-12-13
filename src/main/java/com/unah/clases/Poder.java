package com.unah.clases;

import javafx.scene.paint.Color;

/** Ventaja temporal y refuerzos asociados de la horda. */
public enum Poder {
    IMPULSO("Impulso", "I", "#64e8b0", 1.35, 1, 0, 1, 0.10),
    RAFAGA("Ráfaga", "R", "#ffcf65", 1, 1, 0.18, 2, 0.20),
    MUNICION("Munición pesada", "M", "#ff8479", 1, 3, 0.32, 3, 0.30);

    public static final double DURACION = 10;

    public final String nombre;
    public final String simbolo;
    public final Color color;
    public final double velocidadJugador;
    public final int danio;
    public final double intervaloAutomatico;
    public final int refuerzos;
    public final double velocidadEnemigaExtra;

    Poder(String nombre, String simbolo, String color, double velocidadJugador,
          int danio, double intervaloAutomatico, int refuerzos, double velocidadEnemigaExtra) {
        this.nombre = nombre;
        this.simbolo = simbolo;
        this.color = Color.web(color);
        this.velocidadJugador = velocidadJugador;
        this.danio = danio;
        this.intervaloAutomatico = intervaloAutomatico;
        this.refuerzos = refuerzos;
        this.velocidadEnemigaExtra = velocidadEnemigaExtra;
    }
}
