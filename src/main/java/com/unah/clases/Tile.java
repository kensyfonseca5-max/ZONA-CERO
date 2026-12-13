package com.unah.clases;

import com.unah.App;
import javafx.scene.shape.Rectangle;
import javafx.scene.canvas.GraphicsContext;

public class Tile {
    private static final String[] SPRITES_PELIGRO = {
        "alambre", "toxico", "electrico"
    };
	private int x;
	private int y;
	//Parametros dentro de la imagen principal
	private int altoImagen;
	private int anchoImagen;
	private int xImagen;
	private int yImagen;
	private String indiceImagen;
	private int velocidad;
	private int invertir=1;
    private int tipoTile;
	public Tile(int x, int y, int anchoImagen, int altoImagen, int xImagen, int yImagen, String indiceImagen,
			int velocidad) {
		super();
		this.x = x;
		this.y = y;
		this.altoImagen = altoImagen;
		this.anchoImagen = anchoImagen;
		this.xImagen = xImagen;
		this.yImagen = yImagen;
		this.indiceImagen = indiceImagen;
		this.velocidad = velocidad;
	}
	
	public Tile(int tipoTile,int x, int y, String indiceImagen, int velocidad){
        this.tipoTile=tipoTile;
		this.x = x;
		this.y = y;
		this.indiceImagen = indiceImagen;
		this.velocidad = velocidad;
		//this.invertir = invertir;
		switch(tipoTile){
			case 1:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 0;
				this.yImagen = 0;
			break;
			case 2:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 0;
				this.yImagen = 70;
			break;
			case 3:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 0;
				this.yImagen = 140;
			break;
			case 4:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 490;
				this.yImagen = 558;
			break;
			case 5:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 560;
				this.yImagen = 558;
			break;
			case 6:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 560;
				this.yImagen = 698;
			break;
			case 666:
				this.altoImagen = 70;
				this.anchoImagen = 70;
				this.xImagen = 70;
				this.yImagen = 558;
			break;
		}
	}
	
	public int getX() {
		return x;
	}
	public void setX(int x) {
		this.x = x;
	}
	public int getY() {
		return y;
	}
	public void setY(int y) {
		this.y = y;
	}
	public int getAltoImagen() {
		return altoImagen;
	}
	public void setAltoImagen(int altoImagen) {
		this.altoImagen = altoImagen;
	}
	public int getAnchoImagen() {
		return anchoImagen;
	}
	public void setAnchoImagen(int anchoImagen) {
		this.anchoImagen = anchoImagen;
	}
	public int getxImagen() {
		return xImagen;
	}
	public void setxImagen(int xImagen) {
		this.xImagen = xImagen;
	}
	public int getyImagen() {
		return yImagen;
	}
	public void setyImagen(int yImagen) {
		this.yImagen = yImagen;
	}
	public String getIndiceImagen() {
		return indiceImagen;
	}
	public void setIndiceImagen(String indiceImagen) {
		this.indiceImagen = indiceImagen;
	}
	public int getVelocidad() {
		return velocidad;
	}
	public void setVelocidad(int velocidad) {
		this.velocidad = velocidad;
	}
    public boolean esObstaculo() { return tipoTile == 2; }

    /** Cruce de un segmento con el tile ampliado por el cuerpo que se mueve. */
    public boolean intercepta(double inicioX, double inicioY, double finX, double finY,
                              double ancho, double alto, double camara) {
        double dx = finX - inicioX, dy = finY - inicioY;
        double izquierda = x - ancho, derecha = x + anchoImagen;
        double arriba = y + camara - alto, abajo = y + camara + altoImagen;
        if (Math.max(inicioX, finX) < izquierda || Math.min(inicioX, finX) > derecha
            || Math.max(inicioY, finY) < arriba || Math.min(inicioY, finY) > abajo) return false;
        double entrada = 0, salida = 1;
        if (dx != 0) {
            double t1 = (izquierda - inicioX) / dx, t2 = (derecha - inicioX) / dx;
            entrada = Math.max(entrada, Math.min(t1, t2));
            salida = Math.min(salida, Math.max(t1, t2));
        }
        if (dy != 0) {
            double t1 = (arriba - inicioY) / dy, t2 = (abajo - inicioY) / dy;
            entrada = Math.max(entrada, Math.min(t1, t2));
            salida = Math.min(salida, Math.max(t1, t2));
        }
        return entrada <= salida;
    }

	public Rectangle obtenerRectangulo(double desplazamiento) {

    return new Rectangle(
        this.x,
        this.y + desplazamiento,
        this.anchoImagen,
        this.altoImagen
    );
}
	
	public void pintar(GraphicsContext graficos) {
    pintar(graficos, 0);
}

public void pintar(GraphicsContext graficos, double desplazamiento) {
    double pantallaY = y + desplazamiento;
    if (pantallaY > App.ALTO || pantallaY + altoImagen < 0) return;
    if (tipoTile == 1) {
        graficos.drawImage(App.imagenes.get("muro"),x,pantallaY,anchoImagen,altoImagen);
        graficos.setFill(javafx.scene.paint.Color.rgb(15,25,30,0.24));
        graficos.fillRect(x,pantallaY,anchoImagen,altoImagen);
    } else {
        pintarPeligro(graficos, pantallaY);
    }
}

private void pintarPeligro(GraphicsContext graficos, double pantallaY) {
    int variante = Math.floorMod(y / 70, SPRITES_PELIGRO.length);
    graficos.drawImage(App.imagenes.get(SPRITES_PELIGRO[variante]), x, pantallaY, anchoImagen, altoImagen);
}

	
}

/*
if (condicion)
	verdadero
else 
	falso
	
	
condicion?verdadero:falso;*/
