package controlador;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingWorker;
import modelo.Equipo;
import modelo.EstrategiaSimulacion;
import modelo.Partida;
import modelo.Torneo;
import modelo.TorneoException;
import modelo.TorneoListener;
import persistencia.TorneoDAO;

public class TorneoController {
    private final Torneo torneo;
    private final TorneoDAO dao;
    private final HistorialComandos historial = new HistorialComandos();

    public TorneoController(Torneo torneo, TorneoDAO dao) {
        this.torneo = torneo;
        this.dao = dao;
    }

    public Torneo.Estado estado() {
        return torneo.estado();
    }

    public List<Torneo.Posicion> tabla() {
        return torneo.getTabla();
    }

    public void observar(TorneoListener listener) {
        torneo.addListener(listener);
    }

    public void dejarDeObservar(TorneoListener listener) {
        torneo.removeListener(listener);
    }

    public void agregarEquipo(String nombre, String nivel) {
        var equipos = new ArrayList<>(estado().equipos());
        equipos.add(new Equipo(nombre, entero(nivel, "El nivel")));
        cambiar(new Torneo.Estado(equipos, estado().partidas()));
    }

    public void registrar(Equipo local, Equipo visitante, String marcadorLocal,
                           String marcadorVisitante, Partida anterior) {
        if (local == null || visitante == null) {
            throw new TorneoException("Selecciona los dos equipos.");
        }
        var partida = new Partida(local, visitante, entero(marcadorLocal, "El marcador local"),
                entero(marcadorVisitante, "El marcador visitante"));
        if (anterior == null) {
            agregarResultados(List.of(partida));
        } else {
            var partidas = new ArrayList<>(estado().partidas());
            int indice = partidas.indexOf(anterior);
            if (indice < 0) {
                throw new TorneoException("La partida ya no está en el torneo.");
            }
            partidas.set(indice, partida);
            cambiar(new Torneo.Estado(estado().equipos(), partidas));
        }
    }

    public void agregarResultados(Collection<Partida> nuevas) {
        if (!nuevas.isEmpty()) {
            var partidas = new ArrayList<>(estado().partidas());
            partidas.addAll(nuevas);
            cambiar(new Torneo.Estado(estado().equipos(), partidas));
        }
    }

    public SimulacionWorker prepararSimulacion(EstrategiaSimulacion estrategia,
                                               Consumer<SimulacionWorker> alTerminar) {
        return new SimulacionWorker(estado(), estrategia, alTerminar);
    }

    public void guardar(Consumer<SwingWorker<Void, Void>> alTerminar) {
        Torneo.Estado copia = estado();
        ejecutarIO(() -> {
            dao.guardar(copia);
            return null;
        }, alTerminar);
    }

    public void cargar(Consumer<SwingWorker<Torneo.Estado, Void>> alTerminar) {
        ejecutarIO(dao::cargar, alTerminar);
    }

    private <T> void ejecutarIO(Callable<T> trabajo, Consumer<SwingWorker<T, Void>> alTerminar) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                alTerminar.accept(this);
            }
        }.execute();
    }

    public void cambiar(Torneo.Estado siguiente) {
        if (!estado().equals(siguiente)) {
            historial.ejecutar(new CambiarTorneoCmd(torneo, estado(), siguiente));
        }
    }

    public void deshacer() {
        historial.deshacer();
    }

    public void rehacer() {
        historial.rehacer();
    }

    public boolean puedeDeshacer() {
        return historial.puedeDeshacer();
    }

    public boolean puedeRehacer() {
        return historial.puedeRehacer();
    }

    private static int entero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.strip());
        } catch (NumberFormatException e) {
            throw new TorneoException(campo + " debe ser un número entero.");
        }
    }
}
