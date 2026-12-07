package modelo;

import java.util.concurrent.ThreadLocalRandom;

public class SimulacionPorNivel implements EstrategiaSimulacion {
    @Override
    public Partida simular(Equipo local, Equipo visitante) {
        int a = 0;
        int b = 0;
        double probabilidadLocal = (double) local.nivel() / (local.nivel() + visitante.nivel());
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
