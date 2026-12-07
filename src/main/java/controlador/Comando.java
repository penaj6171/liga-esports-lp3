package controlador;

public interface Comando {
    void ejecutar();
    void deshacer();

    /** Texto corto para los botones, por ejemplo «agregar Fénix». */
    String descripcion();
}
