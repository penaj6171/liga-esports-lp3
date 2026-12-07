package controlador;

import java.util.List;
import modelo.Equipo;
import modelo.Partida;
import modelo.Torneo;

/**
 * Al ejecutarse recuerda en qué posición estaba el equipo y qué partidas jugó,
 * para que deshacer lo devuelva tal cual.
 */
public class EliminarEquipoCmd implements Comando {
    private final Torneo torneo;
    private final Equipo equipo;
    private int posicion;
    private List<Partida> partidas = List.of();

    public EliminarEquipoCmd(Torneo torneo, Equipo equipo) {
        this.torneo = torneo;
        this.equipo = equipo;
    }

    @Override
    public void ejecutar() {
        posicion = torneo.estado().equipos().indexOf(equipo);
        partidas = torneo.eliminarEquipo(equipo);
    }

    @Override
    public void deshacer() {
        torneo.insertarEquipo(posicion, equipo, partidas);
    }

    @Override
    public String descripcion() {
        return "eliminar " + equipo.nombre();
    }
}
