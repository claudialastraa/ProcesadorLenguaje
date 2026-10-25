package main.java.myjs.ts;

import java.util.LinkedHashMap;
import java.util.Map;

public class EntradaTS {
    public final String lexema;

    // Mantén orden de inserción (sale más “bonito” en el volcado)
    public final Map<String, String> atributos = new LinkedHashMap<>();

    public boolean esParametro = false; // parámetro de función
    public int modoParametro = 1;       // 1 = por valor, 2 = por referencia

    public boolean esVector = false;
    public int tamVector = 0;

    public EntradaTS(String lexema) {
        this.lexema = lexema;
    }
}
