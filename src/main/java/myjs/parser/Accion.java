package main.java.myjs.parser;

public final class Accion {
    public final TipoAccion tipo;
    public final int arg; // SHIFT -> estado; REDUCE -> numRegla

    private Accion(TipoAccion tipo, int arg) {
        this.tipo = tipo;
        this.arg = arg;
    }

    public static Accion shift(int estado) { return new Accion(TipoAccion.SHIFT, estado); }
    public static Accion reduce(int regla) { return new Accion(TipoAccion.REDUCE, regla); }
    public static Accion accept()          { return new Accion(TipoAccion.ACCEPT, 0); }
}

