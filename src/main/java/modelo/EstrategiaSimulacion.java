package modelo;

import java.util.List;

public interface EstrategiaSimulacion {
    /** previas: partidas ya jugadas, por si la estrategia necesita el historial. */
    Partida simular(Equipo local, Equipo visitante, List<Partida> previas);
}
