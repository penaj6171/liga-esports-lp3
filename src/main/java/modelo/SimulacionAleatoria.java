package modelo;

import java.util.concurrent.ThreadLocalRandom;

public class SimulacionAleatoria implements EstrategiaSimulacion {
    @Override
    public Partida simular(Equipo local, Equipo visitante) {
        var azar = ThreadLocalRandom.current();
        return new Partida(local, visitante, azar.nextInt(4), azar.nextInt(4));
    }

    @Override
    public String toString() {
        return "Aleatoria";
    }
}
