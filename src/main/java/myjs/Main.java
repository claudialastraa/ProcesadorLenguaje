package main.java.myjs;

import java.nio.file.*;
import java.io.*;
import java.util.*;

import main.java.myjs.lexer.*;
import main.java.myjs.parser.*;
import main.java.myjs.semantico.*;

public class Main {
  public static void main(String[] args) throws Exception {
            if (args.length == 0) {
            System.err.println("Uso: java Lexer <archivo_entrada> [archivo_salida_tokens] [archivo_ts] [archivo_parse] [archivo_errores]");
            System.exit(1);
            }

            Path in = Paths.get(args[0]);
            Path outTokens = (args.length >= 2) ? Paths.get(args[1]) : Paths.get("tokens.txt");
            Path outTS     = (args.length >= 3) ? Paths.get(args[2]) : Paths.get("ts.txt");
            Path outParse  = (args.length >= 4) ? Paths.get(args[3]) : Paths.get("parse.txt");
            Path outErrores= (args.length >= 5) ? Paths.get(args[4]) : Paths.get("errores.txt");

            String source = Files.readString(in);

            // 1.TOKENS

            Lexer lx = new Lexer(source);

            // ------------------ Generar tokens ------------------
            try (BufferedWriter bw = Files.newBufferedWriter(outTokens)) {
                Token tok;

                do {
                    tok = lx.nextToken();
                    bw.write(lx.genTokenLine(tok));
                    bw.newLine();
                } while (tok.tipo != TipoToken.EOF);
            }
            System.out.println("Fichero de tokens generado en: " + outTokens.toAbsolutePath());

            // ------------------ 3. Parse ascendente ------------------
            Lexer lx2 = new Lexer(source); // nuevo lexer para el parser

            
            Path rutaGram = (args.length >= 6) ? Paths.get(args[5]) : Paths.get("src/main/resources/gramatica.txt");
            Gramatica g = Gramatica.cargar(rutaGram);
            LRTable t = LR1Generator.generar(g);

            ParserLR parser = new ParserLR(t, g);
            parser.setLexer(lx2);
            // semántico usa la TS global del lexer (por compatibilidad)
            AnalizadorSemantico sem = new AnalizadorSemantico(lx2.TSglobal);
            parser.setSemantico(sem);
            parser.parse();

            // ------------------ Volcado TS (global + locales) ------------------
            sem.volcarTablas(outTS.toString());
            System.out.println("Fichero de TS generado en: " + outTS.toAbsolutePath());


            EscritorParse.escribirAscendente(outParse.toString(), parser.getReducciones());
            System.out.println("Fichero de parse generado en: " + outParse.toAbsolutePath());

            // ------------------ Guardar errores ------------------
            List<String> erroresTotales = new ArrayList<>(); // lista combinada de errores
            erroresTotales.addAll(lx.getErrores()); // errores del léxico
            erroresTotales.addAll(parser.getErrores()); // errores del parser
            erroresTotales.addAll(sem.getErrores());
            try (BufferedWriter ew = Files.newBufferedWriter(outErrores)) {
                for (String e : erroresTotales) {
                    ew.write(e);
                    ew.newLine();
                }
            }
            System.out.println("Fichero de errores generado en: " + outErrores.toAbsolutePath());
        }
    }
