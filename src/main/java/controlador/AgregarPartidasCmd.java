package controlador;

import java.util.List;
import modelo.Partida;
import modelo.Torneo;

/**
 * Sirve para registrar un resultado (una partida) y para una simulacion (varias).
 * Guarda solo esas partidas: deshacer las quita y rehacer las vuelve a poner iguales.
 */
public record AgregarPartidasCmd(Torneo torneo, List<Partida> partidas) implements Comando {
    public AgregarPartidasCmd {
        partidas = List.copyOf(partidas);
    }

    @Override
    public void ejecutar() {
        torneo.agregarPartidas(partidas);
    }

    @Override
    public void deshacer() {
        torneo.quitarPartidas(partidas);
    }

    @Override
    public String descripcion() {
        Partida primera = partidas.get(0);
        return partidas.size() == 1
                ? "registrar " + primera.local() + " vs " + primera.visitante()
                : "simular " + partidas.size() + " partidas";
    }
}
