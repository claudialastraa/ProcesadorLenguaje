package main.java.myjs.semantico;


public enum TipoDato {
    INT, FLOAT, BOOLEAN, STRING, VOID, FUNCTION, ERROR;

    public boolean esNumerico() { return this == INT || this == FLOAT; }
    public boolean esError() { return this == ERROR; }
}
