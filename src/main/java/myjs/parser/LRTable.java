package main.java.myjs.parser;

import main.java.myjs.lexer.TipoToken;

import java.util.HashMap;
import java.util.Map;

public final class LRTable {
    private final Map<Integer, Map<TipoToken, Accion>> accion = new HashMap<>();
    private final Map<Integer, Map<String, Integer>> goTo = new HashMap<>();

    public Accion getAction(int estado, TipoToken terminal) {
        return accion.getOrDefault(estado, Map.of()).get(terminal);
    }

    public Integer getGoto(int estado, String noTerminal) {
        return goTo.getOrDefault(estado, Map.of()).get(noTerminal);
    }

    public void putAction(int st, TipoToken t, Accion a) {
        var row = accion.computeIfAbsent(st, k -> new HashMap<>());
        Accion prev = row.get(t);
        if (prev != null && (prev.tipo != a.tipo || prev.arg != a.arg)) {
            throw new IllegalStateException(
                    "Conflicto ACTION en estado " + st + " con " + t + ": " +
                    prev.tipo + "(" + prev.arg + ") vs " + a.tipo + "(" + a.arg + ")"
            );
        }
        row.put(t, a);
    }

    public void putGoto(int st, String nt, int next) {
        goTo.computeIfAbsent(st, k -> new HashMap<>()).put(nt, next);
    }
}
