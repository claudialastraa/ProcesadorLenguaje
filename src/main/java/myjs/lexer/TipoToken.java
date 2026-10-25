package main.java.myjs.lexer;

public enum TipoToken {
    // Palabras clave
    BOOLEAN,
    DO,        // "do"
    FLOAT,
    FUNCTION,
    IF,
    INT,
    LET,
    READ,
    RETURN,
    STRINGKW,
    VOID,
    WHILE,     // "while"
    WRITE,

    // Identificadores y literales
    ID,        // [A-Za-z_][A-Za-z0-9_]*
    NUM,       // [0-9]+
    REAL,      // real con '.' y/o exponente
    STRING,    // '...'

    // Operadores aritm./asignación/especiales
    PLUS,      // +
    ASSIGN,    // =
    ORASSIGN,  // |=

    // Operadores relacionales / negación
    EQ,        // ==
    NEQ,       // !=
    NOT,       // !

    // Delimitadores
    IPAREM,    // (
    DPAREM,    // )
    IBRACE,    // {
    DBRACE,    // }
    COMMA,     // ,
    SEMI,      // ;

    EOF,       // fin de entrada
    DESCONOCIDO
}
