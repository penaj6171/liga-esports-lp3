package vista;

import controlador.TorneoController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import modelo.Equipo;
import modelo.TorneoListener;

public class PanelPosiciones extends JPanel implements TorneoListener {
    private final TorneoController controlador;
    private final TablaPosicionesModel modelo = new TablaPosicionesModel();
    private final JTable tabla = new JTable(modelo);
    private final JLabel resumen = new JLabel();

    public PanelPosiciones(TorneoController controlador, Action eliminar, Runnable alSeleccionar) {
        super(new BorderLayout(0, 8));
        this.controlador = controlador;
        setBorder(new EmptyBorder(12, 0, 0, 0));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> alSeleccionar.run());
        tabla.setRowHeight(30);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(270);
        // Clic en la cabecera: ordena por esa columna (otro clic invierte el orden)
        tabla.setAutoCreateRowSorter(true);
        var renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor,
                    boolean seleccionado, boolean enfocado, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionado, enfocado, fila, columna);
                setHorizontalAlignment(columna == 1 ? LEFT : CENTER);
                if (!seleccionado) {
                    // la fila del modelo es la posición real, aunque la vista esté ordenada por otra columna
                    int posicion = tabla.convertRowIndexToModel(fila);
                    boolean lider = posicion == 0 && !controlador.estado().partidas().isEmpty();
                    boolean campeon = lider && controlador.estado().terminado();
                    setBackground(campeon ? new Color(0xF5B92E) : lider ? new Color(0xFFE2A0) : tabla.getBackground());
                    setForeground(lider ? new Color(0x36250B) : tabla.getForeground());
                }
                if (columna == 1 && tabla.convertRowIndexToModel(fila) == 0 && controlador.estado().terminado()) {
                    setText("★ " + valor + "  (campeón)");
                }
                return this;
            }
        };
        tabla.setDefaultRenderer(String.class, renderer);
        tabla.setDefaultRenderer(Integer.class, renderer);
        add(resumen, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        var pie = new JPanel(new BorderLayout(12, 0));
        pie.add(new JButton(eliminar), BorderLayout.WEST);
        pie.add(new JLabel("Victoria 3 pts. · Empate 1 pt. · Dif. = a favor menos en contra · Clic en la cabecera para ordenar"),
                BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
        torneoActualizado();
    }

    /** Equipo de la fila seleccionada, o null si no hay ninguna. */
    public Equipo equipoSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : modelo.equipoEn(tabla.convertRowIndexToModel(fila));
    }

    @Override
    public void torneoActualizado() {
        var estado = controlador.estado();
        var campeon = controlador.campeon();
        if (campeon.isPresent()) {
            resumen.setText("¡Torneo terminado! Campeón: " + campeon.get().equipo());
        } else {
            resumen.setText(estado.equipos().isEmpty() ? "Agrega equipos para comenzar."
                    : "%d equipos · %d partidas registradas".formatted(estado.equipos().size(), estado.partidas().size()));
        }
        modelo.actualizar(controlador.tabla());
    }
}
