package modelo;

public record Partida(Equipo local, Equipo visitante, int marcadorLocal, int marcadorVisitante) {
    public Partida {
        if (local.clave().equals(visitante.clave())) {
            throw new TorneoException("Selecciona dos equipos distintos.");
        }
        if (marcadorLocal < 0 || marcadorLocal > 99 || marcadorVisitante < 0 || marcadorVisitante > 99) {
            throw new TorneoException("Cada marcador debe estar entre 0 y 99.");
        }
    }

    public boolean enfrenta(Equipo a, Equipo b) {
        return (local.equals(a) && visitante.equals(b)) || (local.equals(b) && visitante.equals(a));
    }

    @Override
    public String toString() {
        return "%s   %d – %d   %s".formatted(local, marcadorLocal, marcadorVisitante, visitante);
    }
}
