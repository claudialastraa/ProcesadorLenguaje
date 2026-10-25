package main.java.myjs.semantico;

import java.util.*;

public final class Atributo {
    public String tipo;        // "ent" | "real" | "logico" | "cadena" | "void" | "error" | null
    public String lexema;      // para ID
    public Integer valInt;     // para NUM si quieres
    public Double valReal;     // para REAL si quieres
    public String valStr;      // para STRING si quieres
    public int linea = -1;

    // para listas (params / args) cuando lo necesitemos
    public List<String> listaTipos;
    // Atributo.java
    public List<String> listaOps;      // para W: "+", "==", "!="
    public List<String> listaLexemas;  // para args/params si te interesa (opcional)

    public static Atributo vacio() { return new Atributo(); }

    public static Atributo conTipo(String t, int linea) {
        Atributo a = new Atributo();
        a.tipo = t;
        a.linea = linea;
        return a;
    }
}
