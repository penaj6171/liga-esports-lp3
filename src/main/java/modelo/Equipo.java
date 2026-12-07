package modelo;

import java.util.Locale;

public record Equipo(String nombre, int nivel) {
    public Equipo {
        nombre = nombre.strip();
        if (nombre.isBlank() || nombre.length() > 50) {
            throw new TorneoException("Ingresa un nombre de 1 a 50 caracteres.");
        }
        if (nivel < 1 || nivel > 100) {
            throw new TorneoException("El nivel debe estar entre 1 y 100.");
        }
    }

    public String clave() {
        return nombre.toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
