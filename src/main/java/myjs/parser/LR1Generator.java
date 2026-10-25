package main.java.myjs.parser;

import main.java.myjs.lexer.TipoToken;

import java.util.*;

public final class LR1Generator {
    private static final String EPS = "λ";

    // prodNum = 0 significa producción aumentada g.aug
    private record Item1(int prodNum, int dot, String la) {}

    public static LRTable generar(Gramatica g) {
        var first = calcularFIRST(g);

        // Colección canónica LR(1)
        List<Set<Item1>> C = new ArrayList<>();
        Map<Set<Item1>, Integer> id = new HashMap<>();
        Map<Integer, Map<String, Integer>> trans = new HashMap<>();

        // I0 = closure({ [S' -> .S, EOF] })
        Set<Item1> I0 = closure(g, first, Set.of(new Item1(0, 0, "eof")));
        C.add(I0);
        id.put(I0, 0);

        ArrayDeque<Set<Item1>> q = new ArrayDeque<>();
        q.add(I0);

        while (!q.isEmpty()) {
            var I = q.poll();
            int i = id.get(I);

            Set<String> simbolos = new LinkedHashSet<>();
            for (Item1 it : I) {
                Produccion p = (it.prodNum() == 0) ? g.aug : g.get(it.prodNum());
                if (it.dot() < p.rhsLen()) simbolos.add(p.rhs().get(it.dot()));
            }

            for (String X : simbolos) {
                var J = gotoSet(g, first, I, X);
                if (J.isEmpty()) continue;

                Integer j = id.get(J);
                if (j == null) {
                    j = C.size();
                    C.add(J);
                    id.put(J, j);
                    q.add(J);
                }
                trans.computeIfAbsent(i, k -> new HashMap<>()).put(X, j);
            }
        }

        // Construir ACTION/GOTO LR(1)
        LRTable table = new LRTable();

        for (int i = 0; i < C.size(); i++) {
            var I = C.get(i);

            // GOTO para no terminales
            for (var e : trans.getOrDefault(i, Map.of()).entrySet()) {
                String X = e.getKey();
                int j = e.getValue();
                if (g.noTerminales.contains(X)) table.putGoto(i, X, j);
            }

            for (Item1 it : I) {
                Produccion p = (it.prodNum() == 0) ? g.aug : g.get(it.prodNum());

                if (it.dot() < p.rhsLen()) {
                    // SHIFT si lo que viene es terminal
                    String a = p.rhs().get(it.dot());
                    if (g.terminales.contains(a)) {
                        Integer j = trans.getOrDefault(i, Map.of()).get(a);
                        if (j == null) throw new IllegalStateException("No hay transición desde estado " + i + " con símbolo '" + a + "'");
                        TipoToken tt = Gramatica.tokFromGrammar(a);
                        if (tt == null) throw new IllegalStateException("No puedes usar λ en ACTION");
                        table.putAction(i, tt, Accion.shift(j));
                    }
                } else {
                    // Punto al final
                    if (it.prodNum() == 0) {
                        if ("eof".equals(it.la())) table.putAction(i, TipoToken.EOF, Accion.accept());
                    } else {
                        // REDUCE solo con su lookahead (LR(1))
                        String a = it.la();
                        if (!EPS.equals(a)) {
                            TipoToken tt = Gramatica.tokFromGrammar(a);
                            if (tt == null) throw new IllegalStateException("No puedes usar λ en ACTION");
                            table.putAction(i, tt, Accion.reduce(it.prodNum()));
                        }
                    }
                }
            }
        }

        return table;
    }

    // ---------------- LR(1): closure/goto ----------------
    private static Set<Item1> closure(Gramatica g, Map<String, Set<String>> first, Set<Item1> I) {
        LinkedHashSet<Item1> res = new LinkedHashSet<>(I);
        boolean changed;

        do {
            changed = false;
            var snapshot = new ArrayList<>(res);

            for (Item1 it : snapshot) {
                Produccion p = (it.prodNum() == 0) ? g.aug : g.get(it.prodNum());
                if (it.dot() >= p.rhsLen()) continue;

                String B = p.rhs().get(it.dot());
                if (!g.noTerminales.contains(B)) continue;

                // beta = lo que va después de B
                List<String> beta = p.rhs().subList(it.dot() + 1, p.rhsLen());

                // FIRST(beta + lookahead)
                ArrayList<String> seq = new ArrayList<>(beta);
                seq.add(it.la());
                Set<String> las = firstDeSecuencia(seq, first);

                var prodsB = g.porLhs.getOrDefault(B, List.of());
                for (Produccion pb : prodsB) {
                    for (String b : las) {
                        if (EPS.equals(b)) continue;
                        Item1 nuevo = new Item1(pb.num(), 0, b);
                        if (res.add(nuevo)) changed = true;
                    }
                }
            }
        } while (changed);

        return Set.copyOf(res);
    }

    private static Set<Item1> gotoSet(Gramatica g, Map<String, Set<String>> first, Set<Item1> I, String X) {
        LinkedHashSet<Item1> moved = new LinkedHashSet<>();

        for (Item1 it : I) {
            Produccion p = (it.prodNum() == 0) ? g.aug : g.get(it.prodNum());
            if (it.dot() < p.rhsLen() && X.equals(p.rhs().get(it.dot()))) {
                moved.add(new Item1(it.prodNum(), it.dot() + 1, it.la()));
            }
        }

        if (moved.isEmpty()) return Set.of();
        return closure(g, first, moved);
    }

    // ---------------- FIRST helpers ----------------
    private static Map<String, Set<String>> calcularFIRST(Gramatica g) {
        Map<String, Set<String>> first = new HashMap<>();

        for (String t : g.terminales) first.put(t, new LinkedHashSet<>(Set.of(t)));
        for (String nt : g.noTerminales) first.putIfAbsent(nt, new LinkedHashSet<>());

        boolean changed;
        do {
            changed = false;

            for (Produccion p : g.pro.values()) {
                String A = p.lhs();
                first.putIfAbsent(A, new LinkedHashSet<>());

                var rhs = p.rhs();
                if (rhs.isEmpty()) {
                    changed |= first.get(A).add(EPS);
                    continue;
                }

                boolean allEps = true;
                for (String X : rhs) {
                    first.putIfAbsent(X, new LinkedHashSet<>());
                    var fx = first.getOrDefault(X, Set.of());

                    for (String a : fx) if (!EPS.equals(a)) changed |= first.get(A).add(a);

                    if (!fx.contains(EPS)) {
                        allEps = false;
                        break;
                    }
                }
                if (allEps) changed |= first.get(A).add(EPS);
            }
        } while (changed);

        Map<String, Set<String>> out = new HashMap<>();
        for (var e : first.entrySet()) out.put(e.getKey(), Set.copyOf(e.getValue()));
        return out;
    }

    private static Set<String> firstDeSecuencia(List<String> seq, Map<String, Set<String>> first) {
        if (seq.isEmpty()) return Set.of(EPS);

        Set<String> res = new LinkedHashSet<>();
        boolean allEps = true;

        for (String X : seq) {
            var fx = first.getOrDefault(X, Set.of());
            for (String a : fx) if (!EPS.equals(a)) res.add(a);

            if (!fx.contains(EPS)) {
                allEps = false;
                break;
            }
        }

        if (allEps) res.add(EPS);
        return res;
    }
}
