package vista;

import controlador.TorneoController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import modelo.TorneoListener;

public class PanelPosiciones extends JPanel implements TorneoListener {
    private final TorneoController controlador;
    private final TablaPosicionesModel modelo = new TablaPosicionesModel();
    private final JLabel resumen = new JLabel();

    public PanelPosiciones(TorneoController controlador) {
        super(new BorderLayout(0, 8));
        this.controlador = controlador;
        setBorder(new EmptyBorder(12, 0, 0, 0));
        var tabla = new JTable(modelo);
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
                    setBackground(lider ? new Color(0xFFE2A0) : tabla.getBackground());
                    setForeground(lider ? new Color(0x36250B) : tabla.getForeground());
                }
                return this;
            }
        };
        tabla.setDefaultRenderer(String.class, renderer);
        tabla.setDefaultRenderer(Integer.class, renderer);
        add(resumen, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(new JLabel("Victoria 3 pts. · Empate 1 pt. · Dif. = a favor menos en contra · Clic en la cabecera para ordenar"),
                BorderLayout.SOUTH);
        torneoActualizado();
    }

    @Override
    public void torneoActualizado() {
        var estado = controlador.estado();
        resumen.setText(estado.equipos().isEmpty() ? "Agrega equipos para comenzar."
                : "%d equipos · %d partidas registradas".formatted(estado.equipos().size(), estado.partidas().size()));
        modelo.actualizar(controlador.tabla());
    }
}
