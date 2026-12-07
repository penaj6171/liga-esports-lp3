package controlador;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingWorker;
import modelo.Equipo;
import modelo.EstrategiaSimulacion;
import modelo.Partida;
import modelo.SimulacionAleatoria;
import modelo.SimulacionPorNivel;
import modelo.SimulacionPorRacha;
import modelo.Torneo;
import modelo.TorneoException;
import modelo.TorneoListener;
import persistencia.TorneoDAO;

public class TorneoController {
    private final Torneo torneo;
    private final TorneoDAO dao;
    private final HistorialComandos historial = new HistorialComandos();
    private final List<EstrategiaSimulacion> estrategias =
            List.of(new SimulacionAleatoria(), new SimulacionPorNivel(), new SimulacionPorRacha());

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

    /** Las estrategias que la vista ofrece en el combo (la vista no crea clases del modelo). */
    public List<EstrategiaSimulacion> estrategias() {
        return estrategias;
    }

    public Torneo.Resumen resumen() {
        return torneo.getResumen();
    }

    public Optional<Torneo.Posicion> campeon() {
        return torneo.getCampeon();
    }

    public void observar(TorneoListener listener) {
        torneo.addListener(listener);
    }

    public void dejarDeObservar(TorneoListener listener) {
        torneo.removeListener(listener);
    }

    public void agregarEquipo(String nombre, String nivel) {
        historial.ejecutar(new AgregarEquipoCmd(torneo, new Equipo(nombre, entero(nivel, "El nivel"))));
    }

    public void eliminarEquipo(Equipo equipo) {
        if (equipo == null) {
            throw new TorneoException("Selecciona un equipo en la tabla.");
        }
        historial.ejecutar(new EliminarEquipoCmd(torneo, equipo));
    }

    public long partidasDe(Equipo equipo) {
        return estado().partidas().stream().filter(p -> p.juega(equipo)).count();
    }

    public void registrar(Equipo local, Equipo visitante, String marcadorLocal,
                           String marcadorVisitante, Partida anterior) {
        if (local == null || visitante == null) {
            throw new TorneoException("Selecciona los dos equipos.");
        }
        var partida = new Partida(local, visitante, entero(marcadorLocal, "El marcador local"),
                entero(marcadorVisitante, "El marcador visitante"));
        historial.ejecutar(anterior == null
                ? new AgregarPartidasCmd(torneo, List.of(partida))
                : new CorregirResultadoCmd(torneo, anterior, partida));
    }

    public void agregarResultados(List<Partida> nuevas) {
        if (!nuevas.isEmpty()) {
            historial.ejecutar(new AgregarPartidasCmd(torneo, nuevas));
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

    /** Reemplaza el torneo completo (al cargar desde la base de datos). */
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

    public String proximoDeshacer() {
        return historial.proximoDeshacer();
    }

    public String proximoRehacer() {
        return historial.proximoRehacer();
    }

    private static int entero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.strip());
        } catch (NumberFormatException e) {
            throw new TorneoException(campo + " debe ser un número entero.");
        }
    }
}
