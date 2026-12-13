package com.unah.clases;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Diez mejores resultados en TXT. Lee tambien el formato anterior de solo puntos. */
public class Clasificacion {
    public record Entrada(String nombre, int puntos) {}

    private final Path archivo = Path.of("puntuaciones.txt");
    private final ArrayList<Entrada> entradas = new ArrayList<>();
    private String mensaje = "";

    public Clasificacion() {
        if (!Files.exists(archivo)) return;
        try {
            for (String linea : Files.readAllLines(archivo)) {
                String[] campos = linea.split("\\t", 2);
                try {
                    int puntos = Integer.parseInt(campos[0].trim());
                    if (puntos >= 0) {
                        String nombre = campos.length == 2 ? campos[1] : "Anonimo";
                        entradas.add(new Entrada(nombre, puntos));
                    }
                } catch (NumberFormatException ignorada) { /* Ignorar lineas invalidas. */ }
            }
            ordenar();
        } catch (IOException e) {
            mensaje = "No se pudo leer la clasificacion.";
        }
    }

    public boolean califica(int puntos) {
        return puntos >= 0 && (entradas.size() < 10 || puntos > entradas.get(9).puntos());
    }

    private void ordenar() {
        entradas.sort(Comparator.comparingInt(Entrada::puntos).reversed());
        if (entradas.size() > 10) entradas.subList(10, entradas.size()).clear();
    }

    public void guardar(int puntos) {
        guardar("Anonimo", puntos);
    }

    public void guardar(String nombre, int puntos) {
        if (!califica(puntos)) return;
        String limpio = nombre.replaceAll("[\\p{Cntrl}]", " ").strip();
        if (limpio.isEmpty()) return;
        limpio = limpio.substring(0, limpio.offsetByCodePoints(0, Math.min(24, limpio.codePointCount(0, limpio.length()))));
        var anteriores = List.copyOf(entradas);
        entradas.add(new Entrada(limpio, puntos));
        ordenar();
        try {
            Files.write(archivo, entradas.stream().map(e -> e.puntos() + "\t" + e.nombre()).toList());
            mensaje = "Puntuacion guardada.";
        } catch (IOException e) {
            entradas.clear();
            entradas.addAll(anteriores);
            mensaje = "No se pudo guardar la puntuacion en TXT.";
        }
    }

    public List<Entrada> getEntradas() { return List.copyOf(entradas); }
    public List<Integer> getPuntuaciones() { return entradas.stream().map(Entrada::puntos).toList(); }
    public String getMensaje() { return mensaje; }
}
