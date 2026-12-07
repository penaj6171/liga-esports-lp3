package vista;

import java.util.List;
import javax.swing.table.AbstractTableModel;
import modelo.Equipo;
import modelo.Torneo.Posicion;

public class TablaPosicionesModel extends AbstractTableModel {
    private static final String[] COLUMNAS = {"Pos.", "Equipo", "Nivel", "PJ", "PG", "PE", "PP", "Dif.", "Pts."};
    private List<Posicion> filas = List.of();

    public void actualizar(List<Posicion> posiciones) {
        filas = posiciones;
        fireTableDataChanged();
    }

    public Equipo equipoEn(int fila) {
        return filas.get(fila).equipo();
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    /** Indica el tipo de cada columna para que el ordenamiento compare números y no textos. */
    @Override
    public Class<?> getColumnClass(int columna) {
        return columna == 1 ? String.class : Integer.class;
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Posicion p = filas.get(fila);
        return switch (columna) {
            case 0 -> fila + 1;
            case 1 -> p.equipo().nombre();
            case 2 -> p.equipo().nivel();
            case 3 -> p.jugadas();
            case 4 -> p.ganadas();
            case 5 -> p.empatadas();
            case 6 -> p.perdidas();
            case 7 -> p.diferencia();
            case 8 -> p.puntos();
            default -> throw new IndexOutOfBoundsException(columna);
        };
    }
}
