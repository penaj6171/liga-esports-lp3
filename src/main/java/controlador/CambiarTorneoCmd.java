package controlador;

import modelo.Torneo;

/**
 * Se usa al cargar desde la base de datos: ahí cambia todo el torneo,
 * así que sí conviene guardar el estado anterior completo.
 */
public record CambiarTorneoCmd(Torneo torneo, Torneo.Estado anterior, Torneo.Estado siguiente)
        implements Comando {
    @Override
    public void ejecutar() {
        torneo.restaurar(siguiente);
    }

    @Override
    public void deshacer() {
        torneo.restaurar(anterior);
    }

    @Override
    public String descripcion() {
        return "cargar torneo";
    }
}
