package app;

import controlador.TorneoController;
import java.nio.file.Path;
import javax.swing.SwingUtilities;
import modelo.Torneo;
import persistencia.TorneoDAO;
import vista.VentanaPrincipal;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            var dao = new TorneoDAO(Path.of("torneo.db"));
            var controlador = new TorneoController(new Torneo(), dao);
            new VentanaPrincipal(controlador).setVisible(true);
        });
    }
}
