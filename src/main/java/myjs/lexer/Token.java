package main.java.myjs.lexer;

public final class Token {
    public final TipoToken tipo;
    public final String lexema;
    public final int pos;
    public final int linea;
    public final int col;

    public Token(TipoToken tipo, String lexema, int pos, int linea, int col) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.pos = pos;
        this.linea = linea;
        this.col = col;
    }

    
}
