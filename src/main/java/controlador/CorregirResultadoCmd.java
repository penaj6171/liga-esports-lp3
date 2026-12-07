package controlador;

import modelo.Partida;
import modelo.Torneo;

/** Guarda el marcador anterior y el nuevo: deshacer pone el anterior en su lugar. */
public record CorregirResultadoCmd(Torneo torneo, Partida anterior, Partida corregida) implements Comando {
    @Override
    public void ejecutar() {
        torneo.reemplazarPartida(anterior, corregida);
    }

    @Override
    public void deshacer() {
        torneo.reemplazarPartida(corregida, anterior);
    }

    @Override
    public String descripcion() {
        return "corregir " + anterior.local() + " vs " + anterior.visitante();
    }
}
