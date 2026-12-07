package vista;

import controlador.TorneoController;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import modelo.Equipo;
import modelo.Partida;
import modelo.TorneoException;

final class Dialogos {
    private Dialogos() {}

    static void equipo(Component padre, TorneoController controlador) {
        var nombre = new JTextField(20);
        var nivel = new JTextField("50");
        var formulario = formulario("Nombre", nombre, "Nivel (1–100)", nivel);
        editar(padre, "Agregar equipo", formulario,
                () -> controlador.agregarEquipo(nombre.getText(), nivel.getText()));
    }

    static void partida(Component padre, TorneoController controlador, Partida anterior) {
        Equipo[] equipos = controlador.estado().equipos().toArray(Equipo[]::new);
        var local = new JComboBox<>(equipos);
        var visitante = new JComboBox<>(equipos);
        var marcadorLocal = new JTextField("0");
        var marcadorVisitante = new JTextField("0");
        if (anterior == null) {
            visitante.setSelectedIndex(1);
        } else {
            local.setSelectedItem(anterior.local());
            visitante.setSelectedItem(anterior.visitante());
            local.setEnabled(false);
            visitante.setEnabled(false);
            marcadorLocal.setText(String.valueOf(anterior.marcadorLocal()));
            marcadorVisitante.setText(String.valueOf(anterior.marcadorVisitante()));
        }
        var formulario = formulario("Equipo local", local, "Equipo visitante", visitante,
                "Marcador local (0–99)", marcadorLocal, "Marcador visitante (0–99)", marcadorVisitante);
        editar(padre, anterior == null ? "Registrar resultado" : "Corregir marcador", formulario,
                () -> controlador.registrar((Equipo) local.getSelectedItem(), (Equipo) visitante.getSelectedItem(),
                        marcadorLocal.getText(), marcadorVisitante.getText(), anterior));
    }

    private static JPanel formulario(Object... campos) {
        var panel = new JPanel(new GridLayout(0, 2, 12, 8));
        for (int i = 0; i < campos.length; i += 2) {
            var etiqueta = new JLabel((String) campos[i]);
            var campo = (Component) campos[i + 1];
            etiqueta.setLabelFor(campo);
            panel.add(etiqueta);
            panel.add(campo);
        }
        return panel;
    }

    private static void editar(Component padre, String titulo, JPanel formulario, Runnable guardar) {
        while (JOptionPane.showConfirmDialog(padre, formulario, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                guardar.run();
                return;
            } catch (TorneoException e) {
                JOptionPane.showMessageDialog(padre, e.getMessage(), titulo, JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
