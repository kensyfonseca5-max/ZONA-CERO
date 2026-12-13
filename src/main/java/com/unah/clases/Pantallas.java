package com.unah.clases;

import com.unah.App;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Pantallas de inicio, resultado y clasificación del mismo Canvas del juego. */
public class Pantallas {
    private static final Color CLARO = Color.web("#f2f4ee");
    private static final Color SUAVE = Color.web("#b5c1bd");
    private static final Color VERDE = Color.web("#d5ef75");
    private static final Color ROJO = Color.web("#ff7969");
    private static final Color PANEL = Color.web("#0d161afa");
    private static final Color LINEA = Color.web("#3d5051");
    private static final Font GRANDE = Font.font("Bahnschrift", FontWeight.BOLD, 71);
    private static final Font RESULTADO = Font.font("Bahnschrift", FontWeight.BOLD, 53);
    private static final Font NUMERO = Font.font("Bahnschrift", FontWeight.BOLD, 41);
    private static final Font BOTON = Font.font("Bahnschrift", FontWeight.BOLD, 22);
    private static final Font TEXTO = Font.font("Bahnschrift", 18);
    private static final Font PEQUENO = Font.font("Bahnschrift", 14);
    private static final LinearGradient SOMBRA = new LinearGradient(0, 0, 0, 1, true,
        CycleMethod.NO_CYCLE, new Stop(0, Color.web("#081013bb")),
        new Stop(0.45, Color.web("#0a1115de")), new Stop(1, Color.web("#080f13")));

    private final GraphicsContext lienzo;
    private final Image fondo;

    public Pantallas(GraphicsContext lienzo, Image fondo) {
        this.lienzo = lienzo;
        this.fondo = fondo;
    }

    public void pintar(String estado, int puntos, int nivel, int avance, Clasificacion clasificacion) {
        lienzo.save();
        lienzo.setTextAlign(TextAlignment.CENTER);
        lienzo.setTextBaseline(VPos.CENTER);
        pintarFondo();
        switch (estado) {
            case "MENU" -> pintarInicio();
            case "CLASIFICACION" -> pintarClasificacion(clasificacion);
            default -> pintarResultado(estado.equals("VICTORIA"), puntos, nivel, avance);
        }
        if (!clasificacion.getMensaje().isBlank() && !estado.equals("MENU"))
            texto(clasificacion.getMensaje(), 300, 727, PEQUENO, SUAVE);
        lienzo.restore();
    }

    private void pintarFondo() {
        lienzo.setFill(Color.web("#101b1e"));
        lienzo.fillRect(0, 0, App.ANCHO, App.ALTO);
        if (fondo != null) {
            double escala = Math.max(App.ANCHO / fondo.getWidth(), App.ALTO / fondo.getHeight());
            double ancho = fondo.getWidth() * escala;
            double alto = fondo.getHeight() * escala;
            lienzo.drawImage(fondo, (App.ANCHO - ancho) / 2, (App.ALTO - alto) / 2, ancho, alto);
        }
        lienzo.setFill(SOMBRA);
        lienzo.fillRect(0, 0, App.ANCHO, App.ALTO);
        lienzo.setFill(LINEA);
        lienzo.fillRect(48, 55, 504, 1);
        lienzo.fillRect(48, 754, 504, 1);
        lienzo.setFill(VERDE);
        lienzo.fillRect(48, 55, 64, 3);
        texto("Arte: Kenney / CC0 e ImageGen", 300, 779, PEQUENO, SUAVE);
    }

    private void pintarInicio() {
        texto("ZONA CERO", 300, 194, GRANDE, CLARO);
        lienzo.setFill(VERDE);
        lienzo.fillRect(272, 247, 56, 3);
        texto("Cruza la ciudad y alcanza la zona de evacuación.", 300, 284, TEXTO, CLARO);
        accion("ENTER", "Iniciar partida", 359, VERDE);

        panel(48, 483, 504, 157);
        texto("CONTROLES", 300, 508, PEQUENO, VERDE);
        texto("Flechas   Moverse      ·      Espacio   Disparar", 300, 544, TEXTO, CLARO);
        texto("← o → + Espacio   Disparo diagonal hacia arriba", 300, 575, PEQUENO, SUAVE);
        texto("C   Ver clasificación", 300, 678, TEXTO, SUAVE);
    }

    private void pintarResultado(boolean victoria, int puntos, int nivel, int avance) {
        Color acento = victoria ? VERDE : ROJO;
        texto(victoria ? "EVACUACIÓN COMPLETADA" : "GAME OVER", 300, 192,
            victoria ? BOTON : RESULTADO, acento);
        texto(victoria ? "Llegaste a la zona de evacuación." : "El superviviente se quedó sin vidas.",
            300, 254, TEXTO, CLARO);

        panel(48, 318, 504, 136);
        lienzo.setFill(LINEA);
        lienzo.fillRect(216, 343, 1, 86);
        lienzo.fillRect(384, 343, 1, 86);
        dato("PUNTOS", Integer.toString(puntos), 132, acento);
        dato("NIVEL", Integer.toString(nivel), 300, CLARO);
        dato("AVANCE", avance + " px", 468, CLARO);

        accion("ENTER", "Jugar de nuevo", 525, acento);
        texto("C   Clasificación      ·      Esc   Menú", 300, 666, TEXTO, SUAVE);
    }

    private void pintarClasificacion(Clasificacion clasificacion) {
        texto("CLASIFICACIÓN", 300, 149, RESULTADO, CLARO);
        panel(48, 222, 504, 370);
        var entradas = clasificacion.getEntradas();
        if (entradas.isEmpty()) texto("Todavía no hay puntuaciones.", 300, 392, TEXTO, SUAVE);
        for (int i = 0; i < entradas.size(); i++) {
            var entrada = entradas.get(i);
            int y = 250 + i * 34;
            texto(Integer.toString(i + 1), 83, y, PEQUENO, VERDE);
            lienzo.setTextAlign(TextAlignment.LEFT);
            texto(entrada.nombre(), 121, y, TEXTO, CLARO);
            lienzo.setTextAlign(TextAlignment.RIGHT);
            texto(Integer.toString(entrada.puntos()), 517, y, TEXTO, CLARO);
            lienzo.setTextAlign(TextAlignment.CENTER);
        }
        texto("Enter   Jugar      ·      Esc   Menú", 300, 666, TEXTO, SUAVE);
    }

    private void dato(String nombre, String valor, double x, Color color) {
        texto(nombre, x, 352, PEQUENO, SUAVE);
        texto(valor, x, 405, NUMERO, color);
    }

    private void accion(String tecla, String etiqueta, double y, Color acento) {
        lienzo.setFill(acento);
        lienzo.fillRoundRect(128, y, 344, 64, 10, 10);
        lienzo.setFill(Color.rgb(8, 16, 15, 0.16));
        lienzo.fillRoundRect(146, y + 18, 65, 28, 6, 6);
        texto(tecla, 178, y + 32, PEQUENO, Color.web("#132019"));
        texto(etiqueta, 323, y + 32, BOTON, Color.web("#132019"));
    }

    private void panel(double x, double y, double ancho, double alto) {
        lienzo.setFill(PANEL);
        lienzo.fillRoundRect(x, y, ancho, alto, 12, 12);
        lienzo.setStroke(LINEA);
        lienzo.setLineWidth(1);
        lienzo.strokeRoundRect(x, y, ancho, alto, 12, 12);
    }

    private void texto(String contenido, double x, double y, Font fuente, Color color) {
        lienzo.setFill(color);
        lienzo.setFont(fuente);
        lienzo.fillText(contenido, x, y);
    }
}
