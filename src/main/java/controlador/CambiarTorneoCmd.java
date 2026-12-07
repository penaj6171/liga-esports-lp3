package controlador;

import modelo.Torneo;

/** Conserva ambos estados para que rehacer restaure los mismos marcadores. */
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
}
