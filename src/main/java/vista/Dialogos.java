package vista;

import controlador.TorneoController;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import modelo.Equipo;
import modelo.Partida;
import modelo.TorneoException;

final class Dialogos {
    private Dialogos() {}

    /** Ventana propia (JDialog modal) para registrar un equipo: nombre y nivel con un deslizador. */
    static void equipo(Frame padre, TorneoController controlador) {
        var dialogo = new JDialog(padre, "Agregar equipo", true);
        var nombre = new JTextField(20);
        var nivel = new JSlider(1, 100, 50);
        var valorNivel = new JLabel("50");
        nivel.setMajorTickSpacing(25);
        nivel.setMinorTickSpacing(5);
        nivel.setPaintTicks(true);
        nivel.addChangeListener(e -> valorNivel.setText(String.valueOf(nivel.getValue())));

        var formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(new EmptyBorder(16, 16, 8, 16));
        var c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        formulario.add(etiqueta("Nombre", nombre), c);
        c.gridx = 1;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(nombre, c);
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;
        formulario.add(etiqueta("Nivel (1–100)", nivel), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(nivel, c);
        c.gridx = 2;
        c.fill = GridBagConstraints.NONE;
        formulario.add(valorNivel, c);
        c.gridx = 1;
        c.gridy = 2;
        c.gridwidth = 2;
        formulario.add(new JLabel("<html><small>Las estrategias «Por nivel» y «Por racha» usan este valor.</small></html>"), c);

        var guardar = new JButton("Guardar");
        var cancelar = new JButton("Cancelar");
        guardar.addActionListener(e -> {
            try {
                controlador.agregarEquipo(nombre.getText(), String.valueOf(nivel.getValue()));
                dialogo.dispose();
            } catch (TorneoException error) {
                JOptionPane.showMessageDialog(dialogo, error.getMessage(), dialogo.getTitle(), JOptionPane.WARNING_MESSAGE);
                nombre.requestFocusInWindow();
            }
        });
        cancelar.addActionListener(e -> dialogo.dispose());
        var botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(guardar);
        botones.add(cancelar);

        dialogo.add(formulario, BorderLayout.CENTER);
        dialogo.add(botones, BorderLayout.SOUTH);
        dialogo.getRootPane().setDefaultButton(guardar); // Enter = Guardar
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
    }

    private static JLabel etiqueta(String texto, JComponent campo) {
        var etiqueta = new JLabel(texto);
        etiqueta.setLabelFor(campo);
        return etiqueta;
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
