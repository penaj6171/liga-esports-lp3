package modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Torneo {
    public record Estado(List<Equipo> equipos, List<Partida> partidas) {
        public Estado {
            equipos = List.copyOf(equipos);
            partidas = List.copyOf(partidas);
            var inscritos = new HashSet<>(equipos);
            var nombres = new HashSet<String>();
            for (Equipo equipo : equipos) {
                if (!nombres.add(equipo.clave())) {
                    throw new TorneoException("Ya hay un equipo llamado " + equipo.nombre() + ".");
                }
            }
            var cruces = new HashSet<Set<Equipo>>();
            for (Partida partida : partidas) {
                if (!inscritos.contains(partida.local()) || !inscritos.contains(partida.visitante())) {
                    throw new TorneoException("La partida contiene un equipo sin registrar.");
                }
                if (!cruces.add(Set.of(partida.local(), partida.visitante()))) {
                    throw new TorneoException("Ya hay un resultado para esos equipos. Usa «Corregir» en Partidas.");
                }
            }
        }
    }

    public record Posicion(Equipo equipo, int jugadas, int ganadas, int empatadas,
                           int perdidas, int diferencia, int puntos) {}

    private static class Estadisticas {
        int ganadas;
        int empatadas;
        int perdidas;
        int diferencia;

        void registrar(int aFavor, int enContra) {
            diferencia += aFavor - enContra;
            if (aFavor > enContra) {
                ganadas++;
            } else if (aFavor == enContra) {
                empatadas++;
            } else {
                perdidas++;
            }
        }

        Posicion posicion(Equipo equipo) {
            return new Posicion(equipo, ganadas + empatadas + perdidas, ganadas,
                    empatadas, perdidas, diferencia, 3 * ganadas + empatadas);
        }
    }

    private Estado estado = new Estado(List.of(), List.of());
    private final List<TorneoListener> listeners = new ArrayList<>();

    public Estado estado() {
        return estado;
    }

    public void restaurar(Estado nuevo) {
        estado = nuevo;
        List.copyOf(listeners).forEach(TorneoListener::torneoActualizado);
    }

    // Operaciones pequeñas que usan los comandos: cada una arma un Estado nuevo
    // (que se valida solo) y avisa a los observadores.

    public void agregarEquipo(Equipo equipo) {
        var equipos = new ArrayList<>(estado.equipos());
        equipos.add(equipo);
        restaurar(new Estado(equipos, estado.partidas()));
    }

    public void quitarEquipo(Equipo equipo) {
        var equipos = new ArrayList<>(estado.equipos());
        if (!equipos.remove(equipo)) {
            throw new TorneoException(equipo.nombre() + " ya no está en el torneo.");
        }
        restaurar(new Estado(equipos, estado.partidas()));
    }

    public void agregarPartidas(List<Partida> nuevas) {
        var partidas = new ArrayList<>(estado.partidas());
        partidas.addAll(nuevas);
        restaurar(new Estado(estado.equipos(), partidas));
    }

    public void quitarPartidas(List<Partida> quitadas) {
        var partidas = new ArrayList<>(estado.partidas());
        partidas.removeAll(quitadas);
        restaurar(new Estado(estado.equipos(), partidas));
    }

    public void reemplazarPartida(Partida anterior, Partida nueva) {
        var partidas = new ArrayList<>(estado.partidas());
        int indice = partidas.indexOf(anterior);
        if (indice < 0) {
            throw new TorneoException("La partida ya no está en el torneo.");
        }
        partidas.set(indice, nueva);
        restaurar(new Estado(estado.equipos(), partidas));
    }

    public void addListener(TorneoListener listener) {
        listeners.add(listener);
    }

    public void removeListener(TorneoListener listener) {
        listeners.remove(listener);
    }

    public List<Posicion> getTabla() {
        var acumulados = new HashMap<Equipo, Estadisticas>();
        estado.equipos().forEach(equipo -> acumulados.put(equipo, new Estadisticas()));
        for (Partida partida : estado.partidas()) {
            acumulados.get(partida.local()).registrar(partida.marcadorLocal(), partida.marcadorVisitante());
            acumulados.get(partida.visitante()).registrar(partida.marcadorVisitante(), partida.marcadorLocal());
        }
        return estado.equipos().stream()
                .map(equipo -> acumulados.get(equipo).posicion(equipo))
                .sorted(Comparator.comparingInt(Posicion::puntos).reversed()
                        .thenComparing(Comparator.comparingInt(Posicion::diferencia).reversed())
                        .thenComparing(Comparator.comparingInt(Posicion::ganadas).reversed())
                        .thenComparing(p -> p.equipo().clave()))
                .toList();
    }
}
