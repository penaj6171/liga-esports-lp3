package vista;

import controlador.TorneoController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import modelo.Equipo;
import modelo.EstrategiaSimulacion;
import modelo.SimulacionAleatoria;
import modelo.SimulacionPorNivel;
import modelo.SimulacionPorRacha;
import modelo.Torneo;
import modelo.TorneoListener;

public class VentanaPrincipal extends JFrame {
    private final TorneoController controlador;
    private final PanelPosiciones posiciones;
    private final PanelPartidos partidos;
    private final PanelEstadisticas estadisticas;
    private final TorneoListener avisoCampeon = this::revisarCampeon; // observador escrito como método
    private Equipo campeonAnunciado;
    private final JLabel estado = new JLabel("Agrega equipos para comenzar.");
    private final JProgressBar progreso = new JProgressBar();
    private final JComboBox<EstrategiaSimulacion> estrategias = new JComboBox<>(
            new EstrategiaSimulacion[] {new SimulacionAleatoria(), new SimulacionPorNivel(), new SimulacionPorRacha()});

    private final Action agregar;
    private final Action eliminar;
    private final Action registrar;
    private final Action simular;
    private final Action guardar;
    private final Action cargar;
    private final Action deshacer;
    private final Action rehacer;
    private boolean ocupado;

    public VentanaPrincipal(TorneoController controlador) {
        super("E-Sports League Manager");
        this.controlador = controlador;
        agregar = accion("Agregar equipo", KeyEvent.VK_N, () -> Dialogos.equipo(this, controlador));
        eliminar = accion("Eliminar equipo", KeyEvent.VK_DELETE, this::eliminarEquipo);
        registrar = accion("Registrar resultado", KeyEvent.VK_R, () -> Dialogos.partida(this, controlador, null));
        simular = accion("Simular pendientes", KeyEvent.VK_M, this::simular);
        guardar = accion("Guardar torneo", KeyEvent.VK_S, this::guardar);
        cargar = accion("Cargar torneo", KeyEvent.VK_O, this::cargar);
        deshacer = accion("Deshacer", KeyEvent.VK_Z, controlador::deshacer);
        rehacer = accion("Rehacer", KeyEvent.VK_Y, controlador::rehacer);
        posiciones = new PanelPosiciones(controlador, eliminar, this::actualizarAcciones);
        partidos = new PanelPartidos(controlador, this::actualizarAcciones);
        estadisticas = new PanelEstadisticas(controlador);
        campeonAnunciado = controlador.campeon().map(Torneo.Posicion::equipo).orElse(null);

        configurarInterfaz();
        controlador.observar(posiciones);
        controlador.observar(partidos);
        controlador.observar(estadisticas);
        controlador.observar(avisoCampeon);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                controlador.dejarDeObservar(posiciones);
                controlador.dejarDeObservar(partidos);
                controlador.dejarDeObservar(estadisticas);
                controlador.dejarDeObservar(avisoCampeon);
            }
        });
        actualizarAcciones();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(960, 520));
        setSize(1040, 620);
        setLocationRelativeTo(null);
    }

    private void configurarInterfaz() {
        var menu = new JMenuBar();
        menu.add(menu("Archivo", guardar, cargar));
        menu.add(menu("Edición", deshacer, rehacer));
        menu.add(menu("Liga", agregar, eliminar, registrar, simular));
        setJMenuBar(menu);

        var contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setBorder(new EmptyBorder(16, 20, 16, 20));
        var cabecera = new JPanel(new BorderLayout(0, 12));
        var titulo = new JLabel("E-Sports League Manager");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 27f));
        titulo.setForeground(new Color(0x115C59));
        cabecera.add(titulo, BorderLayout.NORTH);

        var herramientas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        herramientas.add(new JButton(agregar));
        herramientas.add(new JButton(registrar));
        var etiqueta = new JLabel("Simulación");
        etiqueta.setLabelFor(estrategias);
        herramientas.add(etiqueta);
        herramientas.add(estrategias);
        herramientas.add(new JButton(simular));
        var historial = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        historial.add(new JButton(deshacer));
        historial.add(new JButton(rehacer));
        var barra = new JPanel(new BorderLayout());
        barra.add(herramientas, BorderLayout.WEST);
        barra.add(historial, BorderLayout.EAST);
        cabecera.add(barra, BorderLayout.CENTER);
        contenido.add(cabecera, BorderLayout.NORTH);

        var pestanas = new JTabbedPane();
        pestanas.addTab("Posiciones", posiciones);
        pestanas.addTab("Partidas", partidos);
        pestanas.addTab("Estadísticas", estadisticas);
        contenido.add(pestanas, BorderLayout.CENTER);

        var pie = new JPanel(new BorderLayout(10, 0));
        progreso.setStringPainted(true);
        progreso.setVisible(false);
        pie.add(estado, BorderLayout.CENTER);
        pie.add(progreso, BorderLayout.EAST);
        contenido.add(pie, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    private JMenu menu(String nombre, Action... acciones) {
        var menu = new JMenu(nombre);
        for (Action accion : acciones) {
            menu.add(new JMenuItem(accion));
        }
        return menu;
    }

    private Action accion(String nombre, int tecla, Runnable tarea) {
        var accion = new AbstractAction(nombre) {
            @Override
            public void actionPerformed(ActionEvent e) {
                tarea.run();
                actualizarAcciones();
            }
        };
        accion.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(tecla, KeyEvent.CTRL_DOWN_MASK));
        return accion;
    }

    private void actualizarAcciones() {
        int equipos = controlador.estado().equipos().size();
        long total = controlador.estado().crucesTotales();
        agregar.setEnabled(!ocupado);
        eliminar.setEnabled(!ocupado && posiciones.equipoSeleccionado() != null);
        registrar.setEnabled(!ocupado && equipos >= 2 && controlador.estado().partidas().size() < total);
        simular.setEnabled(registrar.isEnabled());
        guardar.setEnabled(!ocupado);
        cargar.setEnabled(!ocupado);
        deshacer.setEnabled(!ocupado && controlador.puedeDeshacer());
        rehacer.setEnabled(!ocupado && controlador.puedeRehacer());
        deshacer.putValue(Action.SHORT_DESCRIPTION, controlador.puedeDeshacer()
                ? "Deshacer: " + controlador.proximoDeshacer() : "No hay nada que deshacer");
        rehacer.putValue(Action.SHORT_DESCRIPTION, controlador.puedeRehacer()
                ? "Rehacer: " + controlador.proximoRehacer() : "No hay nada que rehacer");
        estrategias.setEnabled(!ocupado);
        partidos.setOcupado(ocupado);
        if (!ocupado) {
            estado.setText(equipos < 2 ? "Registra al menos dos equipos para jugar."
                    : controlador.campeon().map(p -> "Torneo terminado. Campeón: " + p.equipo())
                            .orElse("%d cruces pendientes".formatted(total - controlador.estado().partidas().size())));
        }
    }

    private void iniciarTarea(String mensaje, boolean indeterminada) {
        ocupado = true;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        actualizarAcciones();
        estado.setText(mensaje);
        progreso.setValue(0);
        progreso.setIndeterminate(indeterminada);
        progreso.setString(indeterminada ? "En curso" : null);
        progreso.setVisible(true);
    }

    private <T> void terminarTarea(SwingWorker<T, ?> worker, Consumer<T> aplicar, String mensaje) {
        Exception error = null;
        try {
            aplicar.accept(worker.get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            error = e;
        } catch (ExecutionException | RuntimeException e) {
            error = e;
        } finally {
            progreso.setVisible(false);
            ocupado = false;
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            actualizarAcciones();
        }
        if (error == null) {
            estado.setText(mensaje);
        } else if (isDisplayable()) {
            Throwable causa = error instanceof ExecutionException ? error.getCause() : error;
            JOptionPane.showMessageDialog(this, causa.getMessage(), "No se completó la operación",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarEquipo() {
        Equipo equipo = posiciones.equipoSeleccionado();
        if (equipo == null) {
            return;
        }
        long partidas = controlador.partidasDe(equipo);
        String detalle = partidas == 0 ? "" : "\nTambién se quitarán sus " + partidas
                + (partidas == 1 ? " partida." : " partidas.");
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar a " + equipo + "?" + detalle
                + "\nPuedes recuperarlo con Deshacer (Ctrl+Z).", "Eliminar equipo",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            controlador.eliminarEquipo(equipo);
        }
    }

    /** Cuando se juega el último cruce, felicita al campeón una sola vez. */
    private void revisarCampeon() {
        var campeon = controlador.campeon();
        Equipo equipo = campeon.map(Torneo.Posicion::equipo).orElse(null);
        if (equipo != null && !equipo.equals(campeonAnunciado)) {
            Torneo.Posicion p = campeon.get();
            aplausos();
            // se muestra después de que todas las vistas terminen de actualizarse
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                    "¡" + equipo + " es el campeón del torneo!\n"
                            + p.puntos() + " puntos · " + p.ganadas() + " victorias · diferencia " + p.diferencia(),
                    "Fin del torneo", JOptionPane.INFORMATION_MESSAGE));
        }
        campeonAnunciado = equipo;
    }

    /** Suena sonidos/aplausos.wav. Si el archivo no está o no hay parlantes, sigue sin sonido. */
    private static void aplausos() {
        try (var audio = AudioSystem.getAudioInputStream(new File("sonidos", "aplausos.wav"))) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start(); // suena en su propio hilo, no bloquea la ventana
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException e) {
            // sin sonido no pasa nada
        }
    }

    private void simular() {
        iniciarTarea("Simulando los cruces pendientes…", false);
        var worker = controlador.prepararSimulacion(
                (EstrategiaSimulacion) estrategias.getSelectedItem(),
                terminado -> terminarTarea(terminado, controlador::agregarResultados, "Simulación completada."));
        worker.addPropertyChangeListener(e -> {
            if ("progress".equals(e.getPropertyName()) && ocupado) {
                progreso.setValue((Integer) e.getNewValue());
            }
        });
        worker.execute();
    }

    private void guardar() {
        iniciarTarea("Guardando torneo…", true);
        controlador.guardar(worker -> terminarTarea(worker, sinResultado -> {}, "Torneo guardado en torneo.db."));
    }

    private void cargar() {
        iniciarTarea("Cargando torneo…", true);
        controlador.cargar(worker -> terminarTarea(worker, controlador::cambiar, "Torneo cargado."));
    }
}
