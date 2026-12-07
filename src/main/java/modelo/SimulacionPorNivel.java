package modelo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SimulacionPorNivel implements EstrategiaSimulacion {
    @Override
    public Partida simular(Equipo local, Equipo visitante, List<Partida> previas) {
        double probabilidadLocal = (double) local.nivel() / (local.nivel() + visitante.nivel());
        return alMejorDeTres(local, visitante, probabilidadLocal);
    }

    /** Se juegan 3 mapas; cada uno lo gana el local con la probabilidad dada. */
    static Partida alMejorDeTres(Equipo local, Equipo visitante, double probabilidadLocal) {
        int a = 0;
        int b = 0;
        var azar = ThreadLocalRandom.current();
        for (int mapa = 0; mapa < 3; mapa++) {
            if (azar.nextDouble() < probabilidadLocal) {
                a++;
            } else {
                b++;
            }
        }
        return new Partida(local, visitante, a, b);
    }

    @Override
    public String toString() {
        return "Por nivel";
    }
}
