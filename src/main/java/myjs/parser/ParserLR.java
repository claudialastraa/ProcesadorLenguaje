package main.java.myjs.parser;

import main.java.myjs.lexer.Lexer;
import main.java.myjs.lexer.Token;
import main.java.myjs.lexer.TipoToken;
import main.java.myjs.semantico.Atributo;
import main.java.myjs.semantico.AnalizadorSemantico;
import main.java.myjs.semantico.TipoDato;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;


public final class ParserLR {

    private Lexer lexer;
    private Token siguiente;
    private AnalizadorSemantico sem;

    private final LRTable tabla;
    private final Gramatica gramatica;

    public ParserLR(LRTable tabla, Gramatica gramatica) {
        this.tabla = tabla;
        this.gramatica = gramatica;
    }

    private final List<Integer> reducciones = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();

    public void setLexer(Lexer lexer) { this.lexer = lexer; }
    public List<Integer> getReducciones() { return reducciones; }
    public List<String> getErrores() { return errores; }

    public void setSemantico(AnalizadorSemantico sem) {
        this.sem = sem;
    }


    private void errorSint(String msg) {
        if (errores.size() >= 50) return;
        int linea = (siguiente != null) ? siguiente.linea : -1;
        errores.add("linea: " + linea + " | SINTACTICO | " + msg);
    }

    public void parse() {
        Deque<Integer> pila = new ArrayDeque<>();
        pila.push(0);

        Deque<Atributo> pilaAtributos = new ArrayDeque<>();
        pilaAtributos.push(Atributo.vacio()); // marcador para el estado 0 (opcional)

        siguiente = lexer.nextToken();
        Token anterior = null;

        while (true) {
            int estado = pila.peek();
            Accion act = tabla.getAction(estado, siguiente.tipo);

            if (act == null) {
                if (anterior != null && anterior.tipo == TipoToken.WRITE && siguiente.tipo == TipoToken.SEMI) {
                    errorSint("La instruccion write debe ir seguida de una expresion");
                } else if (anterior != null && anterior.tipo == TipoToken.READ && siguiente.tipo == TipoToken.SEMI) {
                    errorSint("La instruccion read debe ir seguida de un identificador");
                } else if (anterior != null &&
                        (anterior.tipo == TipoToken.ASSIGN || anterior.tipo == TipoToken.ORASSIGN) &&
                        (siguiente.tipo == TipoToken.SEMI || siguiente.tipo == TipoToken.DBRACE)) {
                    errorSint("Falta la expresion en la asignacion");
                } else if (anterior != null && anterior.tipo == TipoToken.RETURN && siguiente.tipo == TipoToken.SEMI) {
                    errorSint("La instruccion return debe ir seguida de una expresion");
                } else if (anterior != null &&
                        (anterior.tipo == TipoToken.PLUS || anterior.tipo == TipoToken.EQ || anterior.tipo == TipoToken.NEQ) &&
                        siguiente.tipo == TipoToken.SEMI) {
                    errorSint("Operador '" + anterior.lexema + "' sin expresion a su izquierda o derecha");
                } else if (anterior != null && anterior.tipo == TipoToken.IF && siguiente.tipo != TipoToken.IPAREM) {
                    errorSint("Sentenca if incompleta o parentesis de condicion que falta");
                } else if (anterior != null && anterior.tipo == TipoToken.WHILE && siguiente.tipo != TipoToken.IBRACE) {
                    errorSint("Sentencia do-while incompleta");
                } else if (anterior != null && anterior.tipo == TipoToken.DO && siguiente.tipo != TipoToken.IBRACE) {
                    errorSint("Sentencia do-while incompleta");
                } else if (anterior != null && anterior.tipo == TipoToken.ID && siguiente.tipo == TipoToken.SEMI) {
                    errorSint("Asignacion o llamada a funcion incompleta para identificador '" + anterior.lexema + "'");
                } else if (anterior != null && anterior.tipo == TipoToken.LET && siguiente.tipo == TipoToken.VOID) {
                    errorSint("No se puede declarar una variable de tipo 'void'");
                } else {
                    String what = (siguiente.tipo == TipoToken.EOF) ? "fin de archivo" : "'" + siguiente.lexema + "'";
                    errorSint("Token inesperado: " + what);
                }

                // recuperación: saltar hasta ; o } o EOF
                while (siguiente.tipo != TipoToken.SEMI &&
                        siguiente.tipo != TipoToken.DBRACE &&
                        siguiente.tipo != TipoToken.EOF) {
                    siguiente = lexer.nextToken();
                }
                if (siguiente.tipo != TipoToken.EOF) siguiente = lexer.nextToken();

                // pop de estados hasta que exista acción con el lookahead actual
                while (pila.size() > 1) {
                    int est = pila.peek();
                    if (tabla.getAction(est, siguiente.tipo) != null) break;
                    pila.pop();
                    if (sem != null && !pilaAtributos.isEmpty()) pilaAtributos.pop();
                }
                continue;
            }

            switch (act.tipo) {
                case SHIFT -> {
                    pila.push(act.arg);
                    if (sem != null) {
                        pilaAtributos.push(sem.onShift(siguiente));
                    }
                    anterior = siguiente;
                    siguiente = lexer.nextToken();
                }
                case REDUCE -> {
                    int regla = act.arg;
                    Produccion p = gramatica.get(regla); // como lo tengas tú

                    int n = p.rhsLen(); // longitud del RHS

                    // 1) pop estados (tu pila SOLO guarda estados)
                    for (int i = 0; i < n; i++) {
                        pila.pop();
                    }

                    // 2) pop atributos RHS
                    List<Atributo> rhs = new ArrayList<>();
                    if (sem != null) {
                        for (int i = 0; i < n; i++) {
                            // debería haber uno por símbolo si SHIFT mete atributos
                            rhs.add(pilaAtributos.pop());
                        }
                        Collections.reverse(rhs); // para que queden en orden RHS
                    }

                    // 3) ejecutar semántica del reduce
                    Atributo lhsAttr = null;
                    if (sem != null) {
                        lhsAttr = sem.onReduce(p, rhs);
                    }

                    // 4) GOTO + push estado
                    int st = pila.peek();
                    Integer next = tabla.getGoto(st, p.lhs());
                    if (next == null) {
                        // error
                        errorSint("GOTO inexistente ...");
                        return;
                    }
                    pila.push(next);

                    // 5) push atributo del LHS
                    if (sem != null) {
                        pilaAtributos.push(lhsAttr);
                    }

                    reducciones.add(regla); // tu salida para el parse
                }
                case ACCEPT -> {
                    return;
                }
            }
        }
    }
}
