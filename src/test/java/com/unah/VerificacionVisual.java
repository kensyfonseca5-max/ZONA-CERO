package com.unah;

import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelReader;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;

/** Prueba de carga y dibujo de los recursos reales. */
public class VerificacionVisual {
    private static volatile Throwable error;
    public static void main(String[] args) throws Exception {
        CountDownLatch fin = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                App app = new App();
                Stage ventana = new Stage();
                app.start(ventana);
                var campo = App.class.getDeclaredField("canvas");
                campo.setAccessible(true);
                Canvas canvas = (Canvas) campo.get(app);
                app.pintar();
                guardar(canvas, "inicio.ppm");
                ventana.getScene().getOnKeyPressed().handle(new KeyEvent(
                    KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
                app.actualizar(1);
                app.disparar();
                app.pintar();
                guardar(canvas, "partida.ppm");

                var campoTiles = App.class.getDeclaredField("tiles");
                campoTiles.setAccessible(true);
                @SuppressWarnings("unchecked")
                var tiles = (java.util.ArrayList<com.unah.clases.Tile>) campoTiles.get(app);
                tiles.removeIf(com.unah.clases.Tile::esObstaculo);
                tiles.add(new com.unah.clases.Tile(2, 160, 280, "tilemap", 0));
                tiles.add(new com.unah.clases.Tile(2, 265, 350, "tilemap", 0));
                tiles.add(new com.unah.clases.Tile(2, 370, 420, "tilemap", 0));
                app.pintar();
                guardar(canvas, "obstaculos.ppm");

                // Mostrar la pantalla final sin abrir el dialogo real de clasificacion.
                var estado = App.class.getDeclaredField("estado");
                estado.setAccessible(true);
                estado.set(app, "DERROTA");
                app.pintar();
                guardar(canvas, "fin.ppm");
                for (String recurso : new String[]{"fondo-menu", "alambre", "toxico", "electrico"})
                    if (!App.imagenes.containsKey(recurso)) throw new AssertionError("Falta " + recurso);
                ventana.close();
                System.out.println("OK: recursos cargados y partida dibujada.");
            } catch (Throwable e) { error=e; }
            finally { fin.countDown(); }
        });
        fin.await();
        Platform.exit();
        if (error!=null) throw new RuntimeException(error);
    }

    private static void guardar(Canvas canvas, String nombre) throws java.io.IOException {
        WritableImage imagen = canvas.snapshot(null, null);
        PixelReader lector = imagen.getPixelReader();
        try (OutputStream archivo = new java.io.BufferedOutputStream(Files.newOutputStream(Path.of(nombre)))) {
            archivo.write("P6\n600 800\n255\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            for (int y = 0; y < 800; y++) {
                for (int x = 0; x < 600; x++) {
                    int color = lector.getArgb(x, y);
                    archivo.write((color >> 16) & 255);
                    archivo.write((color >> 8) & 255);
                    archivo.write(color & 255);
                }
            }
        }
    }
}
