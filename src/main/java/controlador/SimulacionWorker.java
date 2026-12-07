package controlador;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.SwingWorker;
import modelo.Equipo;
import modelo.EstrategiaSimulacion;
import modelo.Partida;
import modelo.Torneo;

public class SimulacionWorker extends SwingWorker<List<Partida>, Void> {
    private final Torneo.Estado estado;
    private final EstrategiaSimulacion estrategia;
    private final Consumer<SimulacionWorker> alTerminar;

    public SimulacionWorker(Torneo.Estado estado, EstrategiaSimulacion estrategia,
                            Consumer<SimulacionWorker> alTerminar) {
        this.estado = estado;
        this.estrategia = estrategia;
        this.alTerminar = alTerminar;
    }

    @Override
    protected List<Partida> doInBackground() {
        List<Equipo> equipos = estado.equipos();
        var jugados = new HashSet<Set<Equipo>>();
        for (Partida partida : estado.partidas()) {
            jugados.add(Set.of(partida.local(), partida.visitante()));
        }

        long pendientes = (long) equipos.size() * (equipos.size() - 1) / 2 - jugados.size();
        var simuladas = new ArrayList<Partida>();
        var previas = new ArrayList<>(estado.partidas());
        for (int i = 0; i < equipos.size(); i++) {
            for (int j = i + 1; j < equipos.size(); j++) {
                Equipo local = equipos.get(i);
                Equipo visitante = equipos.get(j);
                if (!jugados.contains(Set.of(local, visitante))) {
                    Partida partida = estrategia.simular(local, visitante, previas);
                    simuladas.add(partida);
                    previas.add(partida);
                    setProgress((int) (100L * simuladas.size() / pendientes));
                }
            }
        }
        return simuladas;
    }

    @Override
    protected void done() {
        alTerminar.accept(this);
    }
}
