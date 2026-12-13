package com.unah;

import com.unah.clases.*;
import java.lang.reflect.Field;
import java.util.ArrayList;

/** Ejecutar como programa Java con las clases y JavaFX en el classpath. */
public class VerificacionJuego {
    static Object leer(App app, String nombre) throws Exception {
        Field f=App.class.getDeclaredField(nombre); f.setAccessible(true); return f.get(app);
    }
    static void poner(App app, String nombre, Object valor) throws Exception {
        Field f=App.class.getDeclaredField(nombre); f.setAccessible(true); f.set(app,valor);
    }
    static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        App app=new App();
        for (int repeticion=0; repeticion<1000; repeticion++) {
            app.generarMapa();
            int[][] mapa=(int[][])leer(app,"mapa");
            comprobar(mapa.length==60 && mapa[0].length==8,"Dimensiones");
            for (int f=0; f<60; f++) {
                comprobar(mapa[f][0]==1 && mapa[f][7]==1,"Muros");
                int obstaculos=0;
                for (int c=1; c<7; c++) if (mapa[f][c]!=0) {
                    obstaculos++;
                    comprobar(f>2 && f<55 && f%4==0 && c>=2 && c<=5,"Obstaculo incorrecto");
                }
                comprobar(obstaculos==((f>2 && f<55 && f%4==0)?1:0),"Densidad");
                comprobar(mapa[f][1]==0 && mapa[f][6]==0,"Ruta lateral libre");
            }
        }
        app.cargarTiles();
        ArrayList<Enemigo> enemigos=new ArrayList<>();
        poner(app,"enemigos",enemigos);
        poner(app,"balas",new ArrayList<Bala>());
        Item item=new Item(110,200,18,18,"item");
        poner(app,"item",item); poner(app,"item2",new Item(200,200,18,18,"item"));
        JugadorAnimado jugador=new JugadorAnimado(110,397,"megaman",3,"descanso");
        poner(app,"jugadorAnimado",jugador);
        App.arriba=true;
        app.actualizarCamara();
        comprobar((double)leer(app,"desplazamiento")==3,"Avance camara");
        comprobar(item.obtenerRectangulo().getY()==203,"Item ligado al mapa");
        App.arriba=false;
        jugador.setY(500); app.actualizarCamara();
        comprobar((double)leer(app,"desplazamiento")==3,"Sin retroceso");
        poner(app,"desplazamiento",750.0);
        poner(app, "aleatorio", new java.util.Random(11));
        app.generarEnemigos();
        comprobar(enemigos.size()==12,"Tres oleadas de cuatro enemigos");
        app.generarEnemigos(); comprobar(enemigos.size()==12,"No repetir oleada");
        comprobar(enemigos.get(0) instanceof ZombieComun && enemigos.get(1) instanceof ZombieCorredor && enemigos.get(2) instanceof ZombieMutante,"Polimorfismo");
        ArrayList<Tile> tiles=(ArrayList<Tile>)leer(app,"tiles");
        for (int i=0; i<enemigos.size(); i++) {
            var zona = enemigos.get(i).obtenerRectangulo();
            comprobar(zona.getY() + zona.getHeight() < 0, "Aparicion fuera de pantalla");
            for (Tile tile : tiles)
                comprobar(!zona.intersects(tile.obtenerRectangulo(750).getBoundsInLocal()), "Aparicion en obstaculo");
            for (int j=0; j<i; j++)
                comprobar(!zona.intersects(enemigos.get(j).obtenerRectangulo().getBoundsInLocal()), "Aparicion superpuesta");
        }
        var posicionesOriginales = enemigos.stream().map(Enemigo::obtenerRectangulo)
            .map(r -> r.getX() + "," + r.getY()).toList();
        enemigos.clear();
        poner(app, "aleatorio", new java.util.Random(23));
        poner(app, "siguienteOleada", 250.0);
        poner(app, "numeroOleada", 0);
        app.generarEnemigos();
        var posicionesNuevas = enemigos.stream().map(Enemigo::obtenerRectangulo)
            .map(r -> r.getX() + "," + r.getY()).toList();
        comprobar(posicionesOriginales.equals(posicionesNuevas), "Las formaciones son independientes del azar");
        comprobar(enemigos.get(0).obtenerRectangulo().getX() != enemigos.get(4).obtenerRectangulo().getX(),
            "La formacion alterna el lado del zombi comun");
        verificarDireccionDeDisparo();
        verificarRetaguardia();
        verificarPoderes();
        for (int nivel=1; nivel<=4; nivel++) {
            enemigos.clear();
            double avance = nivel * 850 - 25;
            poner(app, "desplazamiento", avance);
            poner(app, "siguienteOleada", avance);
            app.generarEnemigos();
            comprobar(enemigos.size() == nivel + 3, "Cantidad de enemigos por nivel");
            comprobar((double)leer(app, "siguienteOleada") - avance == 220 - 25 * (nivel - 1),
                "Las oleadas se acercan conforme sube el nivel");
        }
        Enemigo corredor = new ZombieCorredor(110, 120);
        JugadorAnimado objetivoDiagonal = new JugadorAnimado(300, 300, "superviviente", 3, "descanso");
        corredor.mover(objetivoDiagonal, java.util.List.of(), 0);
        comprobar(corredor.obtenerRectangulo().getX() > 110 && corredor.obtenerRectangulo().getY() > 120,
            "Persecucion diagonal en espacio libre");
        jugador.setX(110); jugador.setY(70);
        Enemigo zombie=new ZombieMutante(440,700);
        for (int paso=0; paso<3000; paso++) {
            zombie.mover(jugador,tiles,3400);
            for (Tile tile:tiles) comprobar(!zombie.obtenerRectangulo().intersects(tile.obtenerRectangulo(3400).getBoundsInLocal()),"Zombie atraviesa obstaculo");
        }
        comprobar(zombie.obtenerRectangulo().getY()<150,"Zombie bloqueado");
        verificarEsquinas();
        Bala bala = new Bala(100, 200);
        comprobar(bala.obtenerRectangulo().getWidth() == 10
            && bala.obtenerRectangulo().getHeight() == 24, "Tamano de bala");
        bala.mover();
        comprobar(bala.obtenerRectangulo().getY() == 192, "Velocidad de bala conservada");
        JugadorAnimado vulnerable=new JugadorAnimado(0,0,"megaman",3,"descanso");
        vulnerable.recibirDanio(0); vulnerable.recibirDanio(1);
        comprobar(vulnerable.getVidas()==2,"Invulnerabilidad");
        vulnerable.recibirDanio(2); comprobar(vulnerable.getVidas()==1,"Fin invulnerabilidad");
        java.lang.reflect.Method reiniciar=App.class.getDeclaredMethod("reiniciar");
        reiniciar.setAccessible(true); reiniciar.invoke(app);
        poner(app,"desplazamiento",3400.0);
        jugador=(JugadorAnimado)leer(app,"jugadorAnimado");
        jugador.setX(110); jugador.setY(60);
        ((ArrayList<Enemigo>)leer(app,"enemigos")).clear();
        poner(app,"siguienteOleada",3500.0);
        app.actualizar(10);
        comprobar(leer(app,"estado").equals("VICTORIA"),"Victoria");
        comprobar(new Clasificacion().getEntradas().stream().anyMatch(e ->
            e.nombre().equals("Superviviente") && e.puntos() == 1000),
            "La partida guarda el resultado sin dialogo");
        int puntos=jugador.getPuntuacion();
        app.actualizar(11); comprobar(jugador.getPuntuacion()==puntos,"Guardar una sola vez");
        reiniciar.invoke(app);
        comprobar((double)leer(app,"desplazamiento")==0 && ((JugadorAnimado)leer(app,"jugadorAnimado")).getVidas()==3,"Reinicio");
        Clasificacion clasificacion=new Clasificacion();
        for (int n=0;n<15;n++) clasificacion.guardar("Equipo " + n,n*100);
        Clasificacion recuperada=new Clasificacion();
        comprobar(recuperada.getPuntuaciones().size()==10 && recuperada.getPuntuaciones().get(0)==1400,"Persistencia top diez");
        comprobar(recuperada.getEntradas().get(0).nombre().equals("Equipo 14"), "Nombre en el TXT");
        System.out.println("OK: 1000 mapas, ruta, camara, oleadas, navegacion y vidas.");
    }

    private static void verificarPoderes() throws Exception {
        App app = new App();
        JugadorAnimado jugador = new JugadorAnimado(270, 400, "superviviente", 3, "descanso");
        ArrayList<Enemigo> enemigos = new ArrayList<>();
        ArrayList<Bala> balas = new ArrayList<>();
        poner(app, "estado", "JUGANDO");
        poner(app, "jugadorAnimado", jugador);
        poner(app, "enemigos", enemigos);
        poner(app, "balas", balas);
        poner(app, "tiles", new ArrayList<Tile>());
        poner(app, "item", new Item(110, 200, 18, 18, "item"));
        poner(app, "item2", new Botiquin(450, 100));

        @SuppressWarnings("unchecked")
        var potenciadores = (ArrayList<Potenciador>) leer(app, "potenciadores");
        potenciadores.add(new Potenciador(280, 410, Poder.MUNICION));
        app.actualizar(1);
        comprobar(jugador.getPoderActivo() == Poder.MUNICION && enemigos.size() == 3,
            "Recoger la municion pesada activa el poder y llama a tres refuerzos");
        app.disparar();
        comprobar(balas.getFirst().getDanio() == 3, "La bala pesada inflige tres puntos de dano");
        app.disparar();
        comprobar(balas.size() == 1, "El poder respeta el intervalo de disparo");
        poner(app, "disparando", true);
        app.actualizar(1.35);
        comprobar(balas.size() == 2, "Mantener espacio activa el fuego automatico");
        poner(app, "disparando", false);

        enemigos.clear();
        poner(app, "desplazamiento", 250.0);
        app.generarEnemigos();
        comprobar(enemigos.size() == 7, "Durante el poder fuerte la oleada trae tres enemigos extra");

        jugador.actualizarAnimacion(11);
        comprobar(jugador.getPoderActivo() == null, "El poder y la alerta expiran a los diez segundos");
        enemigos.clear();
        poner(app, "desplazamiento", 470.0);
        app.generarEnemigos();
        comprobar(enemigos.size() == 4, "La oleada vuelve a su tamano base");

        jugador.activarPoder(Poder.IMPULSO);
        double x = jugador.getX();
        App.derecha = true;
        jugador.mover();
        App.derecha = false;
        comprobar(jugador.getX() - x > 4, "El impulso aumenta el movimiento del jugador");

        Enemigo normal = new ZombieComun(200, 100);
        Enemigo enAlerta = new ZombieComun(200, 100);
        enAlerta.aplicarAlerta(Poder.MUNICION.velocidadEnemigaExtra);
        normal.mover(jugador, java.util.List.of(), 0);
        enAlerta.mover(jugador, java.util.List.of(), 0);
        double normalY = normal.obtenerRectangulo().getY() - 100;
        double alertaY = enAlerta.obtenerRectangulo().getY() - 100;
        comprobar(Math.abs(alertaY / normalY - 1.30) < 0.001, "La alerta aumenta la velocidad en proporcion");
    }

    private static void verificarRetaguardia() throws Exception {
        App app = new App();
        JugadorAnimado jugador = new JugadorAnimado(270, 400, "superviviente", 3, "descanso");
        Enemigo mutante = new ZombieMutante(410, 389);
        mutante.recibirDanio();
        ArrayList<Enemigo> enemigos = new ArrayList<>();
        enemigos.add(mutante);
        poner(app, "estado", "JUGANDO");
        poner(app, "jugadorAnimado", jugador);
        poner(app, "enemigos", enemigos);
        poner(app, "tiles", new ArrayList<Tile>());
        poner(app, "balas", new ArrayList<Bala>());
        poner(app, "item", new Item(110, 200, 18, 18, "item"));
        poner(app, "item2", new Botiquin(450, 100));
        double yInicial = mutante.obtenerRectangulo().getY();
        App.arriba = true;
        try {
            app.actualizar(1);
            app.actualizar(1.02);
            app.actualizar(1.04);
        } finally {
            App.arriba = false;
        }
        var cuerpo = mutante.obtenerRectangulo();
        comprobar(cuerpo.getY() + cuerpo.getHeight() / 2 > jugador.getY() + 24,
            "El jugador supera al zombi en el eje vertical");
        double camara = (double) leer(app, "desplazamiento");
        comprobar(Math.abs(cuerpo.getY() - camara - yInicial) < 3,
            "El zombi no desaparece ni se reubica al ser adelantado");
        comprobar(enemigos.size() == 1 && enemigos.getFirst() == mutante && jugador.getPuntuacion() == 0,
            "Sigue activo el mismo enemigo sin otorgar puntos");
        comprobar(jugador.getVidas() == 3, "Pasar por el costado no causa dano");
        jugador.setY(400);
        mutante.recibirDanio();
        comprobar(!mutante.estaMuerto(), "El mutante conserva los impactos previos");
        mutante.recibirDanio();
        comprobar(mutante.estaMuerto(), "Adelantar al zombi no restaura su resistencia");
        enemigos.set(0, new ZombieComun(270, 370));
        app.actualizar(2);
        comprobar(jugador.getVidas() == 2, "El contacto por delante sigue causando dano");
        Enemigo comun = enemigos.getFirst();
        var cuerpoComun = comun.obtenerRectangulo();
        comprobar(!jugador.obtenerRectangulo().intersects(cuerpoComun.getBoundsInLocal())
            && cuerpoComun.getY() + cuerpoComun.getHeight() < jugador.getY(),
            "El zombi que golpea retrocede y queda por delante");
        app.disparar();
        for (int paso = 1; paso <= 6; paso++) app.actualizar(2 + paso / 60.0);
        comprobar(enemigos.isEmpty() && jugador.getPuntuacion() == comun.getPuntos(),
            "Un disparo frontal puede destruir al zombi que acaba de golpear");
    }

    private static void verificarDireccionDeDisparo() throws Exception {
        App app = new App();
        poner(app, "estado", "JUGANDO");
        JugadorAnimado jugador = new JugadorAnimado(270, 400, "superviviente", 3, "descanso");
        poner(app, "jugadorAnimado", jugador);
        ArrayList<Enemigo> enemigos = new ArrayList<>();
        ArrayList<Tile> tiles = new ArrayList<>();
        ArrayList<Bala> balas = new ArrayList<>();
        poner(app, "enemigos", enemigos);
        poner(app, "tiles", tiles);
        poner(app, "balas", balas);
        app.disparar();
        comprobarDireccion(balas.removeFirst(), 0, -1, "Sin blanco dispara hacia el norte");
        Enemigo lateral = new ZombieComun(380, 404);
        enemigos.add(lateral);
        app.disparar();
        comprobarDireccion(balas.removeFirst(), 1, 0, "Autoapuntado lateral");
        Enemigo trasero = new ZombieCorredor(275, 470);
        enemigos.add(trasero);
        app.disparar();
        comprobarDireccion(balas.removeFirst(), 0, 1, "Autoapuntado al enemigo trasero mas cercano");
        enemigos.clear();
        enemigos.add(new ZombieComun(345, 240));
        App.abajo = true;
        try {
            app.disparar();
            comprobarDireccion(balas.removeFirst(), 0, 1, "La orden manual trasera tiene prioridad");
        } finally {
            App.abajo = false;
        }
        enemigos.add(new ZombieComun(110, 160));
        tiles.add(new Tile(2, 300, 300, "tilemap", 0));
        app.disparar();
        comprobarDireccion(balas.removeFirst(), -1, -1, "Autoapuntado ignora al blanco tapado");
        Bala descendente = new Bala(200, App.ALTO - 1, 0, 1);
        descendente.mover();
        comprobar(descendente.fueraPantalla(), "Las balas se retiran tambien al salir por abajo");
        jugador.recibirDanio(0);
        Item botiquin = new Botiquin(280, 420);
        jugador.verificarColisiones(botiquin);
        comprobar(botiquin.isCapturado() && jugador.getVidas() == 3, "Efecto del botiquin");
        poner(app, "tiles", new ArrayList<>(java.util.List.of(new Tile(2, 310, 400, "tilemap", 0))));
        jugador.setX(268);
        App.derecha = true;
        try {
            app.moverJugador(2);
            comprobar(jugador.getX() == 268 && !app.colisionConObstaculo(),
                "El obstaculo bloquea al jugador");
            comprobar(leer(app, "estado").equals("JUGANDO") && jugador.getVidas() == 2,
                "El choque quita una vida sin terminar la partida");
            app.moverJugador(2.1);
            comprobar(jugador.getVidas() == 2, "La invulnerabilidad evita dano continuo");
            App.arriba = true;
            for (int paso = 0; paso < 30; paso++) {
                app.moverJugador(2.1 + paso / 60.0);
                comprobar(!app.colisionConObstaculo(), "No atraviesa el obstaculo al rodearlo");
            }
            comprobar(jugador.getX() > 268 && jugador.getY() + 48 < 400,
                "El jugador puede rodear el obstaculo y continuar");
        } finally {
            App.derecha = App.arriba = false;
        }
    }

    private static void comprobarDireccion(Bala bala, int ladoX, int ladoY, String mensaje) {
        var inicio = bala.obtenerRectangulo();
        bala.mover();
        var fin = bala.obtenerRectangulo();
        double dx = fin.getX() - inicio.getX();
        double dy = fin.getY() - inicio.getY();
        comprobar(Math.signum(dx) == ladoX && Math.signum(dy) == ladoY
            && Math.abs(Math.hypot(dx, dy) - 8) < 0.001, mensaje);
    }

    private static void verificarEsquinas() throws Exception {
        ArrayList<Tile> escenario = new ArrayList<>();
        for (int fila = 0; fila < 60; fila++) {
            escenario.add(new Tile(1,20,fila*70-3400,"tilemap",0));
            escenario.add(new Tile(1,510,fila*70-3400,"tilemap",0));
        }
        escenario.add(new Tile(2,230,100,"tilemap",0));
        // Rodear el bloque desde sus cuatro lados; incluye el giro de la captura.
        int[][] casos = {{49,3,51,4},{51,3,49,4},{50,2,50,4},{50,4,50,2}};
        for (int tipo=0; tipo<3; tipo++) for (int[] caso:casos) {
            for (double inicioCamara : new double[]{0,2672,3400}) {
                Enemigo enemigo = tipo==0 ? new ZombieComun(0,0) :
                    tipo==1 ? new ZombieCorredor(0,0) : new ZombieMutante(0,0);
                double ancho=enemigo.obtenerRectangulo().getWidth();
                double alto=enemigo.obtenerRectangulo().getHeight();
                Field posicionX=Enemigo.class.getDeclaredField("x");
                Field posicionY=Enemigo.class.getDeclaredField("y");
                posicionX.setAccessible(true); posicionY.setAccessible(true);
                posicionX.setDouble(enemigo,20+caso[1]*70+(70-ancho)/2);
                posicionY.setDouble(enemigo,-3400+caso[0]*70+(70-alto)/2+inicioCamara);
                JugadorAnimado objetivo = new JugadorAnimado(20+caso[3]*70+15,
                    (int)(-3400+caso[2]*70+11+inicioCamara),"superviviente",3,"descanso");
                double camara=inicioCamara;
                for (int paso=0; paso<2200; paso++) {
                    if (paso<200) {
                        camara+=0.5;
                        enemigo.desplazar(0.5);
                        objetivo.setY(objetivo.getY()+0.5);
                    }
                    enemigo.mover(objetivo,escenario,camara);
                    for (Tile tile:escenario)
                        comprobar(!enemigo.obtenerRectangulo().intersects(tile.obtenerRectangulo(camara).getBoundsInLocal()),
                            "Colision al doblar: tipo " + tipo);
                }
                comprobar(enemigo.obtenerRectangulo().intersects(objetivo.obtenerRectangulo().getBoundsInLocal()),
                    "Zombi atascado: tipo " + tipo + " desde fila " + caso[0] + " columna " + caso[1]);
            }
        }
        System.out.println("OK: 36 recorridos en esquinas con los tres zombis y camara movil.");
    }
}
