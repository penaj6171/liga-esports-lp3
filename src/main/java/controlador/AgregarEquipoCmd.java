package controlador;

import modelo.Equipo;
import modelo.Torneo;

/** Solo guarda el equipo: deshacer lo quita y rehacer lo vuelve a agregar. */
public record AgregarEquipoCmd(Torneo torneo, Equipo equipo) implements Comando {
    @Override
    public void ejecutar() {
        torneo.agregarEquipo(equipo);
    }

    @Override
    public void deshacer() {
        torneo.quitarEquipo(equipo);
    }

    @Override
    public String descripcion() {
        return "agregar " + equipo.nombre();
    }
}
