package modelo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SimulacionAleatoria implements EstrategiaSimulacion {
    @Override
    public Partida simular(Equipo local, Equipo visitante, List<Partida> previas) {
        var azar = ThreadLocalRandom.current();
        return new Partida(local, visitante, azar.nextInt(4), azar.nextInt(4));
    }

    @Override
    public String toString() {
        return "Aleatoria";
    }
}
