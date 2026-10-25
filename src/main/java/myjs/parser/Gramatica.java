package main.java.myjs.parser;

import main.java.myjs.lexer.TipoToken;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.*;


public final class Gramatica {
    public final Set<String> terminales;
    public final Set<String> noTerminales;
    public final String axioma;

    // producciones reales (1..n) en orden
    public final Map<Integer, Produccion> pro = new LinkedHashMap<>();
    public final Map<String, List<Produccion>> porLhs = new HashMap<>();

    // producción aumentada (0)
    public final Produccion aug;

    private Gramatica(Set<String> t, Set<String> nt, String ax, List<Produccion> producciones) {
        this.terminales = Set.copyOf(t);
        this.noTerminales = Set.copyOf(nt);
        this.axioma = ax;

        for (Produccion p : producciones) {
            pro.put(p.num(), p);
            porLhs.computeIfAbsent(p.lhs(), k -> new ArrayList<>()).add(p);
        }

        String augLhs = ax + "'";
        while (noTerminales.contains(augLhs)) augLhs += "'";
        this.aug = new Produccion(0, augLhs, List.of(ax));
    }

    public Produccion get(int reglaNum) { return pro.get(reglaNum); }

    public List<Produccion> getPorLhs(String lhs) {
        return porLhs.getOrDefault(lhs, List.of());
    }

    public static Gramatica cargar(Path path) throws IOException {
        String txt = Files.readString(path);

        // Normaliza saltos de línea y quita comentarios simples //
        txt = txt.replace("\r\n", "\n");
        StringBuilder sb = new StringBuilder();
        for (String line : txt.split("\n")) {
            int k = line.indexOf("//");
            sb.append(k >= 0 ? line.substring(0, k) : line).append("\n");
        }
        txt = sb.toString();

        Set<String> terminales = extraerConjunto(txt, "Terminales");
        Set<String> noTerminales = extraerConjunto(txt, "NoTerminales");
        String axioma = extraerAxioma(txt);

        // Validación: los terminales deben existir en TipoToken (o ser "lambda"/"λ")
        for (String term : terminales) {
            if (term.equals("lambda") || term.equals("λ")) continue;
            tokFromGrammar(term); // valida que existe
        }

        List<String> reglasTxt = extraerProducciones(txt);
        List<Produccion> producciones = new ArrayList<>();
        int num = 1;

        for (String r : reglasTxt) {
            // formato: A -> X Y Z
            String[] parts = r.split("->");
            if (parts.length != 2) continue;
            String lhs = parts[0].trim();
            String rhsRaw = parts[1].trim();

            List<String> rhs;
            if (rhsRaw.isEmpty() || rhsRaw.equals("lambda") || rhsRaw.equals("λ")) rhs = List.of();
            else rhs = Arrays.asList(rhsRaw.split("\\s+"));

            producciones.add(new Produccion(num++, lhs, rhs));
        }

        return new Gramatica(terminales, noTerminales, axioma, producciones);
    }

    private static Set<String> extraerConjunto(String txt, String nombre) {
        // Captura desde '{' hasta el '}' que CIERRA la declaración (antes de salto de línea o EOF)
        var pat = java.util.regex.Pattern.compile(
                nombre + "\\s*=\\s*\\{(.*?)\\}\\s*(?:\\r?\\n|$)",
                java.util.regex.Pattern.DOTALL
        );
        var m = pat.matcher(txt);
        if (!m.find()) throw new IllegalArgumentException("No encuentro " + nombre + " = {...} en la gramática");

        String inside = m.group(1).replace("\n", " ").replace("\r", " ").trim();

        Set<String> out = new LinkedHashSet<>();
        for (String s : inside.split("\\s+")) {
            if (!s.isBlank()) out.add(s.trim());
        }
        return out;
    }

    private static String extraerAxioma(String txt) {
        var pat = java.util.regex.Pattern.compile("Axioma\\s*=\\s*([A-Za-z_][A-Za-z0-9_']*)");
        var m = pat.matcher(txt);
        if (!m.find()) throw new IllegalArgumentException("No encuentro Axioma = ... en la gramática");
        return m.group(1).trim();
    }

    private static List<String> extraerProducciones(String txt) {
        var pat = java.util.regex.Pattern.compile("Producciones\\s*=\\s*\\{(.*)\\}",
                java.util.regex.Pattern.DOTALL);
        var m = pat.matcher(txt);
        if (!m.find()) throw new IllegalArgumentException("No encuentro Producciones = { ... } en la gramática");
        String block = m.group(1);

        List<String> reglas = new ArrayList<>();
        for (String line : block.split("\n")) {
            String s = line.trim();
            if (s.isBlank()) continue;
            reglas.add(s);
        }
        return reglas;
    }

    public static TipoToken tokFromGrammar(String t) {
        t = t.trim();
        if (t.equals("eof")) return TipoToken.EOF;
        if (t.equals("lambda") || t.equals("λ")) return null; // epsilon no es token

        return switch (t) {
            // palabras clave (en tu gramática vienen en minúsculas)
            case "let" -> TipoToken.LET;
            case "int" -> TipoToken.INT;
            case "float" -> TipoToken.FLOAT;
            case "boolean" -> TipoToken.BOOLEAN;
            case "string" -> TipoToken.STRINGKW;
            case "void" -> TipoToken.VOID;
            case "function" -> TipoToken.FUNCTION;
            case "if" -> TipoToken.IF;
            case "do" -> TipoToken.DO;
            case "while" -> TipoToken.WHILE;
            case "read" -> TipoToken.READ;
            case "write" -> TipoToken.WRITE;
            case "return" -> TipoToken.RETURN;

            // identificadores y literales
            case "id" -> TipoToken.ID;
            case "numero" -> TipoToken.NUM;
            case "real" -> TipoToken.REAL;
            case "cadena" -> TipoToken.STRING;

            // operadores
            case "=" -> TipoToken.ASSIGN;
            case "|=" -> TipoToken.ORASSIGN;
            case "+" -> TipoToken.PLUS;
            case "==" -> TipoToken.EQ;
            case "!=" -> TipoToken.NEQ;
            case "!" -> TipoToken.NOT;

            // delimitadores
            case "(" -> TipoToken.IPAREM;
            case ")" -> TipoToken.DPAREM;
            case "{" -> TipoToken.IBRACE;
            case "}" -> TipoToken.DBRACE;
            case "," -> TipoToken.COMMA;
            case ";" -> TipoToken.SEMI;

            default -> throw new IllegalArgumentException("Terminal de gramática no reconocido: '" + t + "'");
        };
    }
}
