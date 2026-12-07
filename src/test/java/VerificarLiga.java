import controlador.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import javax.swing.*;
import modelo.*;
import persistencia.*;
import vista.*;

public class VerificarLiga {
    static void verificar(boolean valor, String mensaje) {
        if (!valor) throw new AssertionError(mensaje);
    }

    static void invalido(Runnable operacion) {
        try {
            operacion.run();
            throw new AssertionError("Entrada inválida aceptada");
        } catch (TorneoException esperado) {}
    }

    public static void main(String[] args) throws Exception {
        var directorio = Files.createTempDirectory("liga-verificacion");
        var dao = new TorneoDAO(directorio.resolve("torneo.db"));
        var torneo = new Torneo();
        var controller = new TorneoController(torneo, dao);
        var partidas = new CompletableFuture<List<Partida>>();
        SwingUtilities.invokeAndWait(() -> {
            var avisos = new int[2];
            TorneoListener a = () -> avisos[0]++;
            TorneoListener b = () -> avisos[1]++;
            controller.observar(a);
            controller.observar(b);

            invalido(() -> controller.agregarEquipo(" ", "60"));
            invalido(() -> controller.agregarEquipo("Fenix", "101"));
            controller.agregarEquipo("Fénix", "90");
            invalido(() -> controller.agregarEquipo("FÉNIX", "70"));
            controller.agregarEquipo("Cóndores", "45");
            controller.dejarDeObservar(b);
            controller.agregarEquipo("Aurora", "10");
            verificar(Arrays.equals(avisos, new int[]{3, 2}), "Alta y baja Observer");

            var equipos = controller.estado().equipos();
            var local = equipos.get(0);
            var visitante = equipos.get(1);
            invalido(() -> controller.registrar(local, local, "2", "1", null));
            invalido(() -> controller.registrar(local, visitante, "-2", "1", null));
            controller.registrar(local, visitante, "2", "1", null);
            invalido(() -> controller.registrar(visitante, local, "1", "2", null));
            verificar(controller.tabla().get(0).puntos() == 3, "Victoria");
            var original = controller.estado().partidas().get(0);
            controller.registrar(local, visitante, "1", "1", original);
            verificar(controller.tabla().get(0).puntos() == 1, "Empate corregido");
            controller.deshacer();
            verificar(controller.estado().partidas().equals(List.of(original)), "Deshacer corrección");
            controller.rehacer();
            verificar(controller.tabla().get(0).puntos() == 1, "Rehacer corrección");

            // Eliminar equipo: se van sus partidas y deshacer lo devuelve a su lugar
            var antesDeEliminar = controller.estado();
            controller.eliminarEquipo(local);
            verificar(controller.estado().equipos().size() == 2 && controller.estado().partidas().isEmpty(),
                    "Eliminar equipo con sus partidas");
            controller.deshacer();
            verificar(controller.estado().equals(antesDeEliminar), "Deshacer eliminar equipo");
            controller.rehacer();
            controller.deshacer();

            var aleatoria = new SimulacionAleatoria().simular(local, visitante, List.of());
            verificar(aleatoria.marcadorLocal() <= 3 && aleatoria.marcadorVisitante() <= 3, "Estrategia aleatoria");
            var porRacha = new SimulacionPorRacha().simular(local, visitante, controller.estado().partidas());
            verificar(porRacha.marcadorLocal() + porRacha.marcadorVisitante() == 3, "Estrategia por racha");
            var ganada = controller.estado().partidas().get(0);
            verificar(ganada.resultadoPara(ganada.local()) == -ganada.resultadoPara(ganada.visitante()),
                    "Resultado para cada equipo");
            controller.prepararSimulacion(new SimulacionPorNivel(), worker -> {
                try {
                    verificar(SwingUtilities.isEventDispatchThread(), "Finalización en EDT");
                    verificar(worker.getProgress() == 100, "Progreso final");
                    partidas.complete(worker.get());
                } catch (Throwable e) {
                    partidas.completeExceptionally(e);
                }
            }).execute();
        });

        var simuladas = partidas.get(10, TimeUnit.SECONDS);
        verificar(simuladas.size() == 2, "Solo se simulan cruces pendientes");
        verificar(simuladas.stream().allMatch(p -> p.marcadorLocal() + p.marcadorVisitante() == 3),
                "Estrategia por nivel");

        var guardado = new CompletableFuture<Torneo.Estado>();
        SwingUtilities.invokeAndWait(() -> {
            verificar(controller.campeon().isEmpty(), "Sin campeón con cruces pendientes");
            controller.agregarResultados(simuladas);
            verificar(controller.estado().terminado(), "Torneo terminado");
            verificar(controller.campeon().get().equals(controller.tabla().get(0)), "Campeón = primero de la tabla");
            var resumen = controller.resumen();
            verificar(resumen.jugadas() == 3 && resumen.totales() == 3, "Resumen: avance");
            verificar(resumen.mejorAtaque().isPresent() && resumen.mayorDiferencia().isPresent(), "Resumen: destacados");
            int marcadores = controller.estado().partidas().stream()
                    .mapToInt(p -> p.marcadorLocal() + p.marcadorVisitante()).sum();
            verificar(Math.abs(resumen.promedio() - marcadores / 3.0) < 1e-9, "Resumen: promedio");
            var completo = controller.estado();
            controller.deshacer();
            verificar(controller.estado().partidas().size() == 1, "Deshacer lote");
            controller.rehacer();
            verificar(controller.estado().equals(completo), "Rehacer conserva marcadores");
            controller.guardar(worker -> {
                try {
                    worker.get();
                    guardado.complete(completo);
                } catch (Throwable e) {
                    guardado.completeExceptionally(e);
                }
            });
        });

        var completo = guardado.get(10, TimeUnit.SECONDS);
        var cargado = new CompletableFuture<Torneo.Estado>();
        SwingUtilities.invokeAndWait(() -> {
            controller.deshacer();
            controller.cargar(worker -> {
                try {
                    controller.cambiar(worker.get());
                    cargado.complete(controller.estado());
                } catch (Throwable e) {
                    cargado.completeExceptionally(e);
                }
            });
        });
        verificar(cargado.get(10, TimeUnit.SECONDS).equals(completo), "Ida y vuelta SQLite");
        SwingUtilities.invokeAndWait(() -> {
            var ventana = new VentanaPrincipal(controller);
            verificar(ventana.getJMenuBar().getMenuCount() == 3, "Menús");
            var posiciones = new TablaPosicionesModel();
            posiciones.actualizar(controller.tabla());
            verificar(posiciones.getRowCount() == 3, "Tabla de posiciones");
            ventana.dispose();
        });
        try {
            new TorneoDAO(directorio.resolve("no-existe.db")).cargar();
            throw new AssertionError("Cargar sin archivo debería fallar");
        } catch (PersistenciaException esperado) {}
        verificar(controller.estrategias().size() == 3, "Tres estrategias desde el controlador");
        Files.delete(directorio.resolve("torneo.db"));
        Files.delete(directorio);
        System.out.println("OK: validación, Observer, posiciones, corrección, eliminar equipo, campeón, estadísticas, "
                + "undo/redo, 3 estrategias, SwingWorker, SQLite y PersistenciaException.");
    }
}
