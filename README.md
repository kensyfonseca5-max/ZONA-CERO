# Zona Cero

Videojuego de supervivencia en Java y JavaFX. El objetivo es atravesar una
ciudad infestada de zombis y llegar a la zona de evacuación.

## Ejecutar

Requisitos: JDK 25 y Maven. Desde la carpeta que contiene `pom.xml`:

```sh
mvn clean javafx:run
```

## Controles

- **Enter** inicia o reinicia la partida.
- **Flechas** mueven al jugador.
- **Espacio** dispara al zombi visible más cercano.
- **↓ + Espacio** fuerza un disparo hacia atrás.
- **C** abre la clasificación desde el menú o la pantalla de resultado.
- **Esc** vuelve al menú.
ENLACE DE VIDEO EN YOUTUBE: https://youtu.be/ijN9V8jb0hc


## Código

- `src/main/java/com/unah/App.java` contiene el ciclo, el mapa, la cámara y las oleadas.
- `src/main/java/com/unah/clases/` contiene al jugador, los enemigos, los proyectiles,
  los poderes y la clasificación.
- `src/main/resources/` contiene las imágenes y los créditos de los recursos.
- `src/test/java/com/unah/` contiene las verificaciones funcional y visual.

Los puntajes se guardan localmente en `puntuaciones.txt`.
Consulta [INFORME.md](INFORME.md) para ver la descripción del diseño.
