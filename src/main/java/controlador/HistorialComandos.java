package controlador;

import java.util.ArrayDeque;
import java.util.Deque;

public class HistorialComandos {
    private final Deque<Comando> pilaDeshacer = new ArrayDeque<>();
    private final Deque<Comando> pilaRehacer = new ArrayDeque<>();

    public void ejecutar(Comando comando) {
        comando.ejecutar();
        pilaDeshacer.push(comando);
        pilaRehacer.clear();
    }

    public boolean puedeDeshacer() {
        return !pilaDeshacer.isEmpty();
    }

    public boolean puedeRehacer() {
        return !pilaRehacer.isEmpty();
    }

    public String proximoDeshacer() {
        return puedeDeshacer() ? pilaDeshacer.peek().descripcion() : "";
    }

    public String proximoRehacer() {
        return puedeRehacer() ? pilaRehacer.peek().descripcion() : "";
    }

    public void deshacer() {
        if (puedeDeshacer()) {
            pilaDeshacer.peek().deshacer();
            pilaRehacer.push(pilaDeshacer.pop());
        }
    }

    public void rehacer() {
        if (puedeRehacer()) {
            pilaRehacer.peek().ejecutar();
            pilaDeshacer.push(pilaRehacer.pop());
        }
    }
}
