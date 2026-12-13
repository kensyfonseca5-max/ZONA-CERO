package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public abstract class Enemigo {
    public void desplazar(double avance) { y += avance; }
    public void ubicar(double x, double y) {
        this.x = x;
        this.y = y;
        filaRuta = -1;
    }

    private double orientacion = 90;
    private int pasosAnimacion;
    private double factorVelocidad = 1;
    private double factorAlerta = 1;
    private double retrocesoHasta;
    private int filaRuta = -1;
    private int columnaRuta = -1;
    protected double x;
    protected double y;
    protected double velocidad;
    protected int vida;
    protected int puntos;
    protected int ancho;
    protected int alto;

    public Enemigo(double x, double y, double velocidad,
                   int vida, int puntos, int ancho, int alto) {

        this.x = x;
        this.y = y;
        this.velocidad = velocidad;
        this.vida = vida;
        this.puntos = puntos;
        this.ancho = ancho;
        this.alto = alto;
    }

    public void mover(JugadorAnimado jugador) {

        double dx = jugador.getX() - x;
        double dy = jugador.getY() - y;

        double distancia = Math.sqrt(dx * dx + dy * dy);

        if (distancia > velocidad) {

            x += (dx / distancia) * velocidad;
            y += (dy / distancia) * velocidad;
        }
    }

    /** Persecucion directa cuando cabe el zombi. La cuadricula sirve para los desvios. */
    public void mover(JugadorAnimado jugador, java.util.List<Tile> tiles, double camara) {
        double objetivoX = Math.max(90.01, Math.min(509.99 - ancho, jugador.getX() + 20 - ancho / 2.0));
        double objetivoY = jugador.getY() + 24 - alto / 2.0;
        if (caminoLibre(objetivoX, objetivoY, tiles, camara)) {
            filaRuta = -1;
            avanzarHacia(objetivoX, objetivoY, tiles, camara);
            return;
        }
        // Terminar cada tramo antes de elegir el siguiente. Cambiar de casilla
        // al cruzar su borde no significa haber llegado al centro para doblar.
        if (filaRuta >= 0) {
            double rutaX = 20 + columnaRuta * 70 + (70 - ancho) / 2.0;
            double rutaY = -3400 + camara + filaRuta * 70 + (70 - alto) / 2.0;
            avanzarHacia(rutaX, rutaY, tiles, camara);
            if (Math.hypot(x - rutaX, y - rutaY) < 0.001) filaRuta = -1;
            return;
        }
        int fila = Math.max(0, Math.min(59, (int)((y + alto / 2.0 - camara + 3400) / 70)));
        int columna = Math.max(1, Math.min(6, (int)((x + ancho / 2.0 - 20) / 70)));
        int destinoFila = Math.max(0, Math.min(59, (int)((jugador.getY() + 24 - camara + 3400) / 70)));
        int destinoColumna = Math.max(1, Math.min(6, (int)((jugador.getX() + 20 - 20) / 70)));
        boolean[][] ocupado = new boolean[60][8];
        for (Tile tile : tiles) {
            int f = (tile.getY() + 3400) / 70;
            int c = (tile.getX() - 20) / 70;
            ocupado[f][c] = true;
        }
        int[][] distancia = new int[60][8];
        for (int[] linea : distancia) java.util.Arrays.fill(linea, -1);
        java.util.ArrayDeque<int[]> cola = new java.util.ArrayDeque<>();
        cola.add(new int[]{destinoFila, destinoColumna});
        distancia[destinoFila][destinoColumna] = 0;
        int[][] direcciones = {{-1,0},{1,0},{0,-1},{0,1}};
        while (!cola.isEmpty()) {
            int[] actual = cola.remove();
            for (int[] d : direcciones) {
                int f = actual[0]+d[0], c = actual[1]+d[1];
                if (f>=0 && f<60 && c>=1 && c<=6 && !ocupado[f][c] && distancia[f][c]<0) {
                    distancia[f][c] = distancia[actual[0]][actual[1]]+1;
                    cola.add(new int[]{f,c});
                }
            }
        }
        if (fila != destinoFila || columna != destinoColumna) {
            double centroX = 20 + columna * 70 + (70 - ancho) / 2.0;
            double centroY = -3400 + camara + fila * 70 + (70 - alto) / 2.0;
            if (Math.hypot(x - centroX, y - centroY) > 0.001) {
                filaRuta = fila;
                columnaRuta = columna;
                avanzarHacia(centroX, centroY, tiles, camara);
                return;
            }
            int mejorFila=fila, mejorColumna=columna;
            int mejor=distancia[fila][columna];
            for (int[] d : direcciones) {
                int f=fila+d[0], c=columna+d[1];
                if (f>=0 && f<60 && c>=1 && c<=6 && distancia[f][c]>=0 && (mejor<0 || distancia[f][c]<mejor)) {
                    mejor=distancia[f][c]; mejorFila=f; mejorColumna=c;
                }
            }
            objetivoX=20+mejorColumna*70+(70-ancho)/2.0;
            objetivoY=-3400+camara+mejorFila*70+(70-alto)/2.0;
            filaRuta = mejorFila;
            columnaRuta = mejorColumna;
        }
        avanzarHacia(objetivoX, objetivoY, tiles, camara);
    }

    private boolean caminoLibre(double objetivoX, double objetivoY,
                                java.util.List<Tile> tiles, double camara) {
        for (Tile tile : tiles)
            if (tile.intercepta(x, y, objetivoX, objetivoY, ancho, alto, camara)) return false;
        return true;
    }

    public boolean retroceder(JugadorAnimado jugador, java.util.List<Tile> tiles, double camara, double t) {
        retrocesoHasta = t + 0.45;
        var cuerpo = jugador.obtenerRectangulo();
        double centroX = cuerpo.getX() + cuerpo.getWidth() / 2;
        double centroY = cuerpo.getY() + cuerpo.getHeight() / 2;
        double centradoX = Math.max(90.01, Math.min(509.99 - ancho, centroX - ancho / 2));
        double centradoY = centroY - alto / 2;
        int ladoX = x + ancho / 2 < centroX ? -1 : 1;
        int ladoY = y + alto / 2 < centroY ? -1 : 1;
        double margen = Bala.ALTO + 12;
        double norte = cuerpo.getY() - alto - margen;
        double sur = cuerpo.getY() + cuerpo.getHeight() + margen;
        double oeste = cuerpo.getX() - ancho - margen;
        double este = cuerpo.getX() + cuerpo.getWidth() + margen;
        double[][] opciones = {
            {centradoX, ladoY < 0 ? norte : sur},
            {ladoX < 0 ? oeste : este, centradoY},
            {ladoX < 0 ? este : oeste, centradoY},
            {centradoX, ladoY < 0 ? sur : norte}
        };
        for (double[] destino : opciones) {
            if (destino[0] >= 90.01 && destino[0] + ancho <= 509.99
                && destino[1] >= 0 && destino[1] + alto <= com.unah.App.ALTO
                && caminoLibre(destino[0], destino[1], tiles, camara)) {
                ubicar(destino[0], destino[1]);
                return true;
            }
        }
        return false;
    }

    public boolean puedePerseguir(double t) {
        return t >= retrocesoHasta;
    }

    private void avanzarHacia(double objetivoX, double objetivoY,
                             java.util.List<Tile> tiles, double camara) {
        double dx=objetivoX-x, dy=objetivoY-y;
        orientacion=Math.toDegrees(Math.atan2(dy,dx));
        pasosAnimacion++;
        double longitud=Math.hypot(dx,dy);
        if (longitud==0) return;
        double paso=Math.min(velocidad * factorVelocidad * factorAlerta,longitud);
        double anteriorX=x;
        double anteriorY=y;
        x+=dx/longitud*paso;
        y+=dy/longitud*paso;
        if (colisiona(tiles,camara)) {
            x=anteriorX;
            y=anteriorY;
        }
    }

    private boolean colisiona(java.util.List<Tile> tiles, double camara) {
        for (Tile tile : tiles)
            if (obtenerRectangulo().intersects(tile.obtenerRectangulo(camara).getBoundsInLocal())) return true;
        return false;
    }
    public void aplicarDificultad(int nivel) {
        factorVelocidad = 1 + 0.18 * (nivel - 1);
    }

    public void aplicarAlerta(double velocidadExtra) {
        factorAlerta = 1 + velocidadExtra;
    }

    public void recibirDanio() {
        recibirDanio(1);
    }

    public void recibirDanio(int impacto) {
        vida -= impacto;
    }

    public boolean estaMuerto() {
        return vida <= 0;
    }

    public int getPuntos() {
        return puntos;
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }

    protected void pintarSprite(GraphicsContext graficos, double tono, double saturacion) {
        graficos.save();
        graficos.setFill(javafx.scene.paint.Color.rgb(0,0,0,0.25));
        graficos.fillOval(x+2,y+alto-8,ancho-4,12);
        graficos.translate(x+ancho/2.0,y+alto/2.0);
        graficos.rotate(orientacion);
        javafx.scene.effect.ColorAdjust color = new javafx.scene.effect.ColorAdjust();
        color.setHue(tono);
        color.setSaturation(saturacion);
        graficos.setEffect(color);
        String pose = (pasosAnimacion / 20) % 2 == 0 ? "zombi" : "zombi_ataque";
        graficos.drawImage(com.unah.App.imagenes.get(pose),-ancho/2.0,-alto/2.0,ancho,alto);
        graficos.restore();
    }

    public abstract void pintar(GraphicsContext graficos);
}

