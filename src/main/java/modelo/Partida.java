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

    public boolean juega(Equipo equipo) {
        return local.equals(equipo) || visitante.equals(equipo);
    }

    /** 1 si el equipo ganó esta partida, 0 si empató y -1 si perdió. */
    public int resultadoPara(Equipo equipo) {
        int propio = local.equals(equipo) ? marcadorLocal : marcadorVisitante;
        int rival = local.equals(equipo) ? marcadorVisitante : marcadorLocal;
        return Integer.signum(propio - rival);
    }

    /** Sorpresa: ganó el equipo de menor nivel. */
    public boolean fueSorpresa() {
        return (marcadorLocal > marcadorVisitante && local.nivel() < visitante.nivel())
                || (marcadorVisitante > marcadorLocal && visitante.nivel() < local.nivel());
    }

    public int diferencia() {
        return Math.abs(marcadorLocal - marcadorVisitante);
    }

    public boolean enfrenta(Equipo a, Equipo b) {
        return (local.equals(a) && visitante.equals(b)) || (local.equals(b) && visitante.equals(a));
    }

    @Override
    public String toString() {
        return "%s   %d – %d   %s".formatted(local, marcadorLocal, marcadorVisitante, visitante);
    }
}
