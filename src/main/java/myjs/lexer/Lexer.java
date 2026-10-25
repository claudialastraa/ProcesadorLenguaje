package main.java.myjs.lexer;

import java.util.*;
import main.java.myjs.ts.TablaSimbolos;
import main.java.myjs.ts.EntradaTS;

public class Lexer {

    private final String src;
    private int i = 0;
    private int linea = 1;
    private int col = 1;
    private final List<String> errores = new ArrayList<>();
    private static final int MAX_INT_15BITS = 32767;
    private static final int MAX_STRING_LEN = 64;
    private final Map<String,Integer> idPool = new HashMap<>();
    private int nextId = 1;
    private int idIndex(String name) {
        return idPool.computeIfAbsent(name, k -> nextId++);
    }


    private void errorLex(String msg) {
        errores.add("linea: " + linea + " | LEXICO | " + msg);
    }
    public List<String> getErrores() { return errores; }
    private void consumirHasta(char ch) {
        while (!fin() && peek() != ch) next();
            if (!fin()) next(); // consumir ch si estaba
    }

    // ---------------- TS ---------------------
    int desplGlobal = 0;
    int etiqFuncion = 1;
    public TablaSimbolos TSglobal = new TablaSimbolos(1,"GLOBAL");
    TablaSimbolos ts = TSglobal;
    int numParametros = 0;
    String[] tipoParam = new String[10];
    String[] modoParam = new String[10];
    String tipoRetorno = "-";
    Map<String,TablaSimbolos> tablasFunciones = new HashMap<>();

    public Lexer(String source) {
        this.src = source;
    }

    


    // Mapeo de tu enum -> código textual que exige el validador
    private static String tkCode(TipoToken t) {
        switch (t) {
            // Palabras clave (si las añades en tu enum)
            case DO: return "DO";
            case WHILE: return "WHILE";
            case BOOLEAN: return "BOOLEAN";
            case FUNCTION: return "FUNCTION";
            case IF: return "IF";
            case INT: return "INT";
            case LET: return "LET";
            case READ: return "READ";
            case RETURN: return "RETURN";
            case STRINGKW: return "STRINGKW";
            case VOID: return "VOID";
            case WRITE: return "WRITE";
            case FLOAT: return "FLOAT";

            // Literales / id
            case ID: return "ID";
            case NUM: return "NUM";
            case REAL: return "REAL";
            case STRING: return "STRING";
            // Operadores
            case ASSIGN: return "ASSIGN";
            case ORASSIGN: return "ORASSIGN";
            case PLUS: return "PLUS";
            case NOT: return "NOT";
            case EQ: return "EQ";
            case NEQ: return "NEQ";
            // Delimitadores: tu enum usa LPAREN/RPAREN... pero la salida pide I/DPAREM, I/DBRACE
            case IPAREM: return "IPAREM";
            case DPAREM: return "DPAREM";
            case IBRACE: return "IBRACE";
            case DBRACE: return "DBRACE";
            case COMMA: return "COMMA";
            case SEMI: return "SEMI";
            // Otros
            case EOF: return "EOF";
            default: return "DESCONOCIDO";
        }
    }


    private boolean fin() { return i >= src.length(); }
    private char peek()   { return src.charAt(i); }
    private char next() {
        char c = src.charAt(i++);
        if (c == '\n') { linea++; col = 1; }
        else { col++; }
        return c;
    }

    private static boolean L(char c) {
        return (c >= 'A' && c <= 'Z') ||
               (c >= 'a' && c <= 'z') ||
               c == '_';
    }
    private static boolean D(char c) { 
        return (c >= '0' && c <= '9'); 
    }

    // Salta espacios y comentarios //
    private void saltarBlancosYComentarios() {
        boolean loop;
        do {
            loop = false;
            while (!fin() && Character.isWhitespace(peek())) next();

            if (!fin() && peek() == '/') {
                int saveI = i, saveL = linea, saveC = col;
                next(); // consume '/'
                if (!fin() && peek() == '/') {
                    while (!fin() && next() != '\n') { }
                    loop = true;
                } else {
                    i = saveI; linea = saveL; col = saveC;
                }
            }
        } while (loop);
    }

    private void registrarTS(Token t, boolean esFuncion, boolean esVariableGlobal, String tipoVar){
        // Evita duplicados
        boolean existe = ts.entradas.stream().anyMatch(e -> e.lexema.equals(t.lexema));
        if(existe) return;

        if(tipoVar == null && t.tipo == TipoToken.ID && !esFuncion){
            return;
        }

        EntradaTS e = new EntradaTS(t.lexema);

        ts.agregarEntrada(e);
    }

    public Token nextToken() {
        saltarBlancosYComentarios();

        if (fin()) return new Token(TipoToken.EOF, "", i, linea, col);

        int startIndex = i;
        int startLinea = linea;
        int startCol   = col;

        char c = peek();

        // STRING: '...' 
        if (c == '\'') return lexString(startIndex, startLinea, startCol);

        // ID/Keywords → L (L | D)*
        if (L(c)) {
            StringBuilder sb = new StringBuilder();
            sb.append(next());
            while (!fin() && (L(peek()) || D(peek()))) sb.append(next());
            String lex = sb.toString();
            if (lex.equals("boolean"))  return new Token(TipoToken.BOOLEAN,  lex, startIndex, startLinea, startCol);
            else if (lex.equals("do"))       return new Token(TipoToken.DO,       lex, startIndex, startLinea, startCol);
            else if (lex.equals("float"))    return new Token(TipoToken.FLOAT,    lex, startIndex, startLinea, startCol);
            else if (lex.equals("if"))       return new Token(TipoToken.IF,       lex, startIndex, startLinea, startCol);
            else if (lex.equals("int"))      return new Token(TipoToken.INT,      lex, startIndex, startLinea, startCol);
            else if (lex.equals("let"))
                return new Token(TipoToken.LET,"let", startIndex, startLinea, startCol);
            else if (lex.equals("read"))     return new Token(TipoToken.READ,     lex, startIndex, startLinea, startCol);
            else if (lex.equals("return"))   return new Token(TipoToken.RETURN,   lex, startIndex, startLinea, startCol);
            else if (lex.equals("string"))   return new Token(TipoToken.STRINGKW, lex, startIndex, startLinea, startCol);
            else if (lex.equals("void"))     return new Token(TipoToken.VOID,     lex, startIndex, startLinea, startCol);
            else if (lex.equals("while"))    return new Token(TipoToken.WHILE,    lex, startIndex, startLinea, startCol);
            else if (lex.equals("write"))    return new Token(TipoToken.WRITE,    lex, startIndex, startLinea, startCol);
            else if(lex.equals("function")){ return new Token(TipoToken.FUNCTION, lex, startIndex, startLinea, startCol);
            }else {
               return new Token(TipoToken.ID, lex, startIndex, startLinea, startCol);
            }
        }

        // NUM → D+
        if (D(c)) {
            StringBuilder sb = new StringBuilder();
            do { sb.append(next()); } while (!fin() && D(peek()));
            boolean esReal = false; 

            if(!fin() && peek() == '.'){//parete decimal 
                int antesP= sb.length();
                int salvaI = i, salvaLinea = linea, salvaCol = col;
                next(); //'.'
                if(!fin() && D(peek())){
                    esReal = true; 
                    sb.append('.');
                    do{ sb.append(next()); } while(!fin() && D(peek()));
                }else{
                   errorLex("numero real mal formado,falta digito tras'.'") ;
                   i = salvaI; linea = salvaLinea; col = salvaCol;
                    return new Token(TipoToken.NUM, sb.substring(0, antesP),startIndex, startLinea, startCol);
                }
            }
            if(!fin() && (peek() == 'e' || peek() == 'E')){
                esReal = true; 
                int salvaI = i, salvaLinea= linea, salvaCol = col; 
                int beforeExpLen = sb.length();
                sb.append(next());
                if(!fin() &&(peek()== '+' || peek() == '-')) sb.append(next());
                if(!fin() && D(peek())){
                    do{ sb.append(next());} while (!fin() && D(peek()));
                }else{
                    errorLex("exponente sin digitos");
                    i = salvaI; linea = salvaLinea; col = salvaCol;
                    sb.setLength(beforeExpLen);
                }
            }
            if (!esReal) {
                try {
                    long valor = Long.parseLong(sb.toString());
                    if (valor > MAX_INT_15BITS) {
                        errorLex("Numero entero fuera de rango: " + sb.toString());
                    }
                } catch (NumberFormatException e) {
                // Si es tan grande que ni cabe en long, también es fuera de rango
                errorLex("Numero entero fuera de rango: " + sb.toString()+ "se sale del rango permitido");
                }
            }
            return new Token(esReal ? TipoToken.REAL : TipoToken.NUM, sb.toString(),startIndex, startLinea, startCol );
        }

        // Operadores de 2 caracteres
        if (!fin()) {
            if (c == '+') {
                next();
                return new Token(TipoToken.PLUS, "+", startIndex, startLinea, startCol);
            }
            if (c == '|') {
                next();
                if (!fin() && peek() == '=') { 
                    next(); 
                    return new Token(TipoToken.ORASSIGN, "|=", startIndex, startLinea, startCol); 
                }
                errorLex("simbolo ilegal: '|'");
                return new Token(TipoToken.DESCONOCIDO, "|", startIndex, startLinea, startCol);
            }
            
            if (c == '=') {
                next();
                if (!fin() && peek() == '=') { 
                    next(); 
                    return new Token(TipoToken.EQ, "==", startIndex, startLinea, startCol); 
                }
                return new Token(TipoToken.ASSIGN, "=", startIndex, startLinea, startCol);
            }
            if (c == '!') {
                next();
                if (!fin() && peek() == '=') { 
                    next(); 
                    return new Token(TipoToken.NEQ, "!=", startIndex, startLinea, startCol); 
                }
                return new Token(TipoToken.NOT, "!", startIndex, startLinea, startCol);
            }

        }

        // ------- Delimitadores 1 char -------
        switch (c) {
            case '(': next(); return new Token(TipoToken.IPAREM, "(", startIndex, startLinea, startCol);
            case ')': next(); return new Token(TipoToken.DPAREM, ")", startIndex, startLinea, startCol);
            case '{': next(); return new Token(TipoToken.IBRACE, "{", startIndex, startLinea, startCol);
            case '}': next(); return new Token(TipoToken.DBRACE, "}", startIndex, startLinea, startCol);
            case ',': next(); return new Token(TipoToken.COMMA, ",", startIndex, startLinea, startCol);
            case ';': next(); return new Token(TipoToken.SEMI, ";", startIndex, startLinea, startCol);
            default: {
                char bad = next();
                errorLex("simbolo ilegal: '" + bad + "'");
                return new Token(TipoToken.DESCONOCIDO, String.valueOf(bad), startIndex, startLinea, startCol);
            }
        }
    }

    // --------- STRING '...' con escapes \' \\ \n \t ---------
    private Token lexString(int startIndex, int startLinea, int startCol) {
        StringBuilder sb = new StringBuilder();
        next(); // consume '
        boolean cerrado = false;
        boolean demasiadoLarga = false;

        while (!fin()) {
            char c = next();

            if (c == '\n') break; // no cerró antes de EOL

            if (c == '\'') {
                cerrado = true;
                break;
            }

            if (c == '\\') {
                if (fin()) break;
                char e = next();

                switch (e) {
                    case '\\': sb.append('\\'); break;
                    case '\'': sb.append('\''); break;
                    case 'n':  sb.append('\n'); break;
                    case 't':  sb.append('\t'); break;
                    default:   sb.append(e);    break;
                }
            } else {
                sb.append(c);
            }

            if (sb.length() > MAX_STRING_LEN && !demasiadoLarga) {
                errores.add("linea: " + startLinea + " | LEXICO | cadena demasiado larga");
                demasiadoLarga = true;
            }
        }

        if (!cerrado) {
            errores.add("linea: " + startLinea + " | LEXICO | cadena sin cerrar");
            return new Token(TipoToken.DESCONOCIDO, sb.toString(), startIndex, startLinea, startCol);
        }

        return new Token(TipoToken.STRING, sb.toString(), startIndex, startLinea, startCol);
    }

    // --------- Salida <TipoToken,lexema> ---------
    public String genTokenLine(Token t) {
        String attr;
        switch (t.tipo) {
            case STRING:
                String s2 = (t.lexema == null ? "" : t.lexema);
                // Escapamos cualquier comilla simple interna
                s2 = s2.replace("\\", "\\\\").replace("\"", "\\\"");
                attr = "\"" + s2 + "\"";
                break;
            case ID:
                attr = String.valueOf(idIndex(t.lexema)); // <-- ignora esta línea, ver abajo
                break;
            case NUM:
                attr = (t.lexema == null ? "" : t.lexema);
                break;
            case REAL:
                attr = (t.lexema == null ? "" : t.lexema);
                break;
            default:
                attr = "";
        }
        return "<" + tkCode(t.tipo) + ", " + attr + ">";
    }

}
