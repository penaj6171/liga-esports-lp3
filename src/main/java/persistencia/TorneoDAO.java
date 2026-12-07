package persistencia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import modelo.Equipo;
import modelo.Partida;
import modelo.Torneo;
import modelo.TorneoException;

public class TorneoDAO {
    private final Path archivo;

    public TorneoDAO(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
    }

    private String url() {
        return "jdbc:sqlite:" + archivo;
    }

    public void guardar(Torneo.Estado torneo) throws PersistenciaException {
        try {
            escribir(torneo);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el torneo: " + e.getMessage(), e);
        }
    }

    public Torneo.Estado cargar() throws PersistenciaException {
        if (!Files.isRegularFile(archivo)) {
            throw new PersistenciaException("Todavía no hay un torneo guardado en " + archivo + ".");
        }
        try {
            return leer();
        } catch (SQLException | TorneoException e) {
            throw new PersistenciaException("No se pudo leer el torneo guardado: " + e.getMessage(), e);
        }
    }

    private void escribir(Torneo.Estado torneo) throws SQLException {
        try (var conexion = DriverManager.getConnection(url());
             var sql = conexion.createStatement()) {
            sql.execute("PRAGMA foreign_keys = ON");
            conexion.setAutoCommit(false);
            try {
                sql.execute("""
                        CREATE TABLE IF NOT EXISTS equipos (
                            id INTEGER PRIMARY KEY,
                            nombre TEXT NOT NULL,
                            nivel INTEGER NOT NULL
                        )
                        """);
                sql.execute("""
                        CREATE TABLE IF NOT EXISTS partidas (
                            id INTEGER PRIMARY KEY,
                            local INTEGER NOT NULL REFERENCES equipos(id),
                            visitante INTEGER NOT NULL REFERENCES equipos(id),
                            marcador_local INTEGER NOT NULL,
                            marcador_visitante INTEGER NOT NULL
                        )
                        """);
                sql.executeUpdate("DELETE FROM partidas");
                sql.executeUpdate("DELETE FROM equipos");

                var ids = new LinkedHashMap<Equipo, Integer>();
                try (var insertar = conexion.prepareStatement("INSERT INTO equipos VALUES (?, ?, ?)")) {
                    for (Equipo equipo : torneo.equipos()) {
                        int id = ids.size() + 1;
                        ids.put(equipo, id);
                        insertar.setInt(1, id);
                        insertar.setString(2, equipo.nombre());
                        insertar.setInt(3, equipo.nivel());
                        insertar.addBatch();
                    }
                    insertar.executeBatch();
                }
                try (var insertar = conexion.prepareStatement(
                        "INSERT INTO partidas (local, visitante, marcador_local, marcador_visitante) VALUES (?, ?, ?, ?)")) {
                    for (Partida partida : torneo.partidas()) {
                        insertar.setInt(1, ids.get(partida.local()));
                        insertar.setInt(2, ids.get(partida.visitante()));
                        insertar.setInt(3, partida.marcadorLocal());
                        insertar.setInt(4, partida.marcadorVisitante());
                        insertar.addBatch();
                    }
                    insertar.executeBatch();
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    private Torneo.Estado leer() throws SQLException {
        var equipos = new LinkedHashMap<Integer, Equipo>();
        var partidas = new ArrayList<Partida>();
        try (var conexion = DriverManager.getConnection(url());
             var sql = conexion.createStatement()) {
            conexion.setAutoCommit(false);
            try (var filas = sql.executeQuery("SELECT id, nombre, nivel FROM equipos ORDER BY id")) {
                while (filas.next()) {
                    equipos.put(filas.getInt("id"), new Equipo(filas.getString("nombre"), filas.getInt("nivel")));
                }
            }
            try (var filas = sql.executeQuery("SELECT * FROM partidas ORDER BY id")) {
                while (filas.next()) {
                    Equipo local = equipos.get(filas.getInt("local"));
                    Equipo visitante = equipos.get(filas.getInt("visitante"));
                    if (local == null || visitante == null) {
                        throw new SQLException("Una partida hace referencia a un equipo inexistente.");
                    }
                    partidas.add(new Partida(local, visitante, filas.getInt("marcador_local"),
                            filas.getInt("marcador_visitante")));
                }
            }
            conexion.commit();
        }
        return new Torneo.Estado(new ArrayList<>(equipos.values()), partidas);
    }
}
