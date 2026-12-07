package vista;

import controlador.TorneoController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.border.EmptyBorder;
import modelo.Torneo.Posicion;
import modelo.TorneoListener;

/** Tercera vista que observa al torneo: muestra datos curiosos de la liga. */
public class PanelEstadisticas extends JPanel implements TorneoListener {
    private final TorneoController controlador;
    private final JProgressBar avance = new JProgressBar();
    private final JLabel promedio = new JLabel();
    private final JLabel ataque = new JLabel();
    private final JLabel defensa = new JLabel();
    private final JLabel paliza = new JLabel();
    private final JLabel sorpresas = new JLabel();
    private final JLabel empates = new JLabel();

    public PanelEstadisticas(TorneoController controlador) {
        super(new BorderLayout(0, 12));
        this.controlador = controlador;
        setBorder(new EmptyBorder(12, 0, 0, 0));
        avance.setStringPainted(true);
        add(avance, BorderLayout.NORTH);

        var tarjetas = new JPanel(new GridLayout(2, 3, 12, 12));
        tarjetas.add(tarjeta("Mejor ataque", ataque));
        tarjetas.add(tarjeta("Mejor defensa", defensa));
        tarjetas.add(tarjeta("Mayor diferencia", paliza));
        tarjetas.add(tarjeta("Promedio de marcador", promedio));
        tarjetas.add(tarjeta("Sorpresas (ganó el de menor nivel)", sorpresas));
        tarjetas.add(tarjeta("Empates", empates));
        add(tarjetas, BorderLayout.CENTER);
        torneoActualizado();
    }

    private static JPanel tarjeta(String titulo, JLabel valor) {
        var panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xB8D4D2)), new EmptyBorder(10, 12, 10, 12)));
        var etiqueta = new JLabel(titulo);
        etiqueta.setForeground(new Color(0x5A6B6A));
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 17f));
        valor.setForeground(new Color(0x115C59));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(valor, BorderLayout.CENTER);
        return panel;
    }

    // Con <html> el texto largo baja a la siguiente línea en vez de cortarse
    private static String texto(String valor) {
        return "<html>" + valor.replace("&", "&amp;").replace("<", "&lt;") + "</html>";
    }

    @Override
    public void torneoActualizado() {
        var r = controlador.resumen();
        avance.setMaximum(Math.max(1, r.totales()));
        avance.setValue(r.jugadas());
        avance.setString(r.totales() == 0 ? "Agrega al menos dos equipos"
                : "Avance del torneo: %d de %d cruces".formatted(r.jugadas(), r.totales()));
        ataque.setText(texto(r.mejorAtaque().map(p -> p.equipo() + " (" + p.aFavor() + " a favor)").orElse("—")));
        defensa.setText(texto(r.mejorDefensa().map(p -> p.equipo() + " (" + p.enContra() + " en contra)").orElse("—")));
        paliza.setText(texto(r.mayorDiferencia().map(Object::toString).orElse("—")));
        promedio.setText(r.jugadas() == 0 ? "—" : "%.1f por partida".formatted(r.promedio()));
        sorpresas.setText(String.valueOf(r.sorpresas()));
        empates.setText(String.valueOf(r.empates()));
    }
}
