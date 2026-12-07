package modelo;

import java.util.List;

/**
 * Como «Por nivel», pero cuenta el momento del equipo: cada victoria en sus
 * últimas 3 partidas le suma ventaja y cada derrota se la resta.
 */
public class SimulacionPorRacha implements EstrategiaSimulacion {
    private static final int ULTIMAS = 3;
    private static final double AJUSTE_POR_PARTIDA = 0.08;

    @Override
    public Partida simular(Equipo local, Equipo visitante, List<Partida> previas) {
        double porNivel = (double) local.nivel() / (local.nivel() + visitante.nivel());
        double ajuste = AJUSTE_POR_PARTIDA * (racha(local, previas) - racha(visitante, previas));
        double probabilidadLocal = Math.max(0.1, Math.min(0.9, porNivel + ajuste));
        return SimulacionPorNivel.alMejorDeTres(local, visitante, probabilidadLocal);
    }

    /** +1 por cada victoria y -1 por cada derrota en sus últimas partidas. */
    static int racha(Equipo equipo, List<Partida> previas) {
        List<Partida> suyas = previas.stream().filter(p -> p.juega(equipo)).toList();
        return suyas.subList(Math.max(0, suyas.size() - ULTIMAS), suyas.size()).stream()
                .mapToInt(p -> p.resultadoPara(equipo))
                .sum();
    }

    @Override
    public String toString() {
        return "Por racha";
    }
}
