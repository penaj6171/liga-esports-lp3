package vista;

import controlador.TorneoController;
import java.awt.BorderLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import modelo.Partida;
import modelo.TorneoListener;

public class PanelPartidos extends JPanel implements TorneoListener {
    private final TorneoController controlador;
    private final DefaultListModel<Partida> modelo = new DefaultListModel<>();
    private final JList<Partida> lista = new JList<>(modelo);
    private final JLabel resumen = new JLabel();
    private final JButton corregir = new JButton("Corregir marcador");
    private boolean ocupado;

    public PanelPartidos(TorneoController controlador, Runnable alEditar) {
        super(new BorderLayout(0, 8));
        this.controlador = controlador;
        setBorder(new EmptyBorder(12, 0, 0, 0));
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(30);
        lista.addListSelectionListener(e -> actualizarBoton());
        corregir.addActionListener(e -> {
            Dialogos.partida(this, controlador, lista.getSelectedValue());
            alEditar.run();
        });
        var acciones = new JPanel(new BorderLayout());
        acciones.add(corregir, BorderLayout.WEST);
        add(resumen, BorderLayout.NORTH);
        add(new JScrollPane(lista), BorderLayout.CENTER);
        add(acciones, BorderLayout.SOUTH);
        torneoActualizado();
    }

    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
        actualizarBoton();
    }

    private void actualizarBoton() {
        corregir.setEnabled(!ocupado && !lista.isSelectionEmpty());
    }

    @Override
    public void torneoActualizado() {
        int seleccion = lista.getSelectedIndex();
        modelo.clear();
        modelo.addAll(controlador.estado().partidas());
        if (seleccion >= 0 && seleccion < modelo.size()) {
            lista.setSelectedIndex(seleccion);
        }
        resumen.setText(modelo.isEmpty() ? "Aún no hay resultados registrados."
                : "Selecciona una partida para corregir su marcador.");
        actualizarBoton();
    }
}
