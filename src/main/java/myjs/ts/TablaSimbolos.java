package main.java.myjs.ts;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption; 
import java.util.*;

public class TablaSimbolos {
    public int numeroTS;
    public String nombreTS;
    public List<EntradaTS> entradas = new ArrayList<>();

    public TablaSimbolos(int numeroTS, String nombreTS) {
        this.numeroTS = numeroTS;
        this.nombreTS = nombreTS;
    }

    public void agregarEntrada(EntradaTS entrada) {
        entradas.add(entrada);
    }

    // Busca SOLO en esta TS. 
    public EntradaTS buscarLocal(String lexema) {
        for (EntradaTS e : entradas) {
            if (e.lexema.equals(lexema)) return e;
        }
        return null;
    }

    // Devuelve la entrada si existe; si no, la crea. 
    public EntradaTS obtenerOCrear(String lexema) {
        EntradaTS e = buscarLocal(lexema);
        if (e != null) return e;
        e = new EntradaTS(lexema);
        entradas.add(e);
        return e;
    }

    // Obtiene un atributo (case-insensitive). 
    public String getAtributo(String lexema, String atributo) {
        EntradaTS e = buscarLocal(lexema);
        if (e == null) return null;

        String target = atributo.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, String> kv : e.atributos.entrySet()) {
            if (kv.getKey().toLowerCase(Locale.ROOT).equals(target)) return kv.getValue();
        }
        return null;
    }

   public void volcar(BufferedWriter bw) throws IOException {
        if (numeroTS == 1) {
            bw.write("TABLA PRINCIPAL #" + numeroTS + ":");
        } else {
            bw.write("TABLA LOCAL #" + numeroTS + ":");
        }
        bw.newLine();

        for (EntradaTS e : entradas) {
            if (e.atributos.isEmpty() && !e.esParametro && !e.esVector) {
                continue;
            }

            bw.write("*LEXEMA: '" + e.lexema + "'");
            bw.newLine();

            bw.write("\tAtributos:");
            bw.newLine();

            String tipo = getAttrCI(e, "tipo");
            if (tipo != null && !tipo.equals("-")) {
                bw.write("\t+ Tipo: '" + tipo + "'");
                bw.newLine();
            }

            List<Map.Entry<String, String>> attrs = new ArrayList<>(e.atributos.entrySet());
            attrs.sort(Comparator.comparingInt(a -> ordenAtributo(a.getKey())));

            for (Map.Entry<String, String> attr : attrs) {
                String k = attr.getKey();
                String v = attr.getValue();

                if (k.equalsIgnoreCase("tipo")) {
                    continue;
                }

                String etiqueta = etiquetaAtributo(k);

                if (esAtributoNumerico(etiqueta, v)) {
                    bw.write("\t+ " + etiqueta + ": " + (v == null ? "-" : v));
                } else {
                    bw.write("\t+ " + etiqueta + ": '" + (v == null ? "-" : v) + "'");
                }

                bw.newLine();
            }

            if (e.esParametro && e.modoParametro == 2 && !existeAttr(e, "Param")) {
                bw.write("\t+ Param: 1");
                bw.newLine();
            }

            if (e.esVector) {
                if (!existeAttr(e, "elementos")) {
                    bw.write("\t+ elementos: '" + e.atributos.getOrDefault("elementos", "-") + "'");
                    bw.newLine();
                }

                if (!existeAttr(e, "tam")) {
                    bw.write("\t+ tam: " + e.tamVector);
                    bw.newLine();
                }
            }
        }

        if (numeroTS > 1) {
            bw.write("----------------------------------------");
            bw.newLine();
        }

        bw.newLine();
    }

    private static String getAttrCI(EntradaTS e, String key) {
    for (Map.Entry<String, String> kv : e.atributos.entrySet()) {
        if (kv.getKey().equalsIgnoreCase(key)) {
            return kv.getValue();
        }
    }
    return null;
}

private static boolean existeAttr(EntradaTS e, String key) {
    return getAttrCI(e, key) != null;
}

private static int ordenAtributo(String k) {
    String l = k.toLowerCase(Locale.ROOT);

    if (l.equals("tipo")) return 0;
    if (l.equals("despl")) return 10;
    if (l.equals("numparam")) return 20;
    if (l.startsWith("tipoparam")) return 30;
    if (l.startsWith("modoparam")) return 40;
    if (l.equals("tiporetorno")) return 50;
    if (l.equals("etiqfuncion")) return 60;
    if (l.equals("param")) return 70;

    return 100;
}

private static String etiquetaAtributo(String k) {
    String l = k.toLowerCase(Locale.ROOT);

    if (l.equals("despl")) return "Despl";
    if (l.equals("numparam")) return "numParam";
    if (l.equals("tiporetorno")) return "TipoRetorno";
    if (l.equals("etiqfuncion")) return "EtiqFuncion";
    if (l.equals("param")) return "Param";
    if (l.equals("tam")) return "tam";

    if (l.startsWith("tipoparam")) {
        String n = k.substring("TipoParam".length());
        try {
            return "TipoParam" + Integer.parseInt(n);
        } catch (Exception ex) {
            return "TipoParam";
        }
    }

    if (l.startsWith("modoparam")) {
        String n = k.substring("ModoParam".length());
        try {
            return "ModoParam" + Integer.parseInt(n);
        } catch (Exception ex) {
            return "ModoParam";
        }
    }

    return k;
}

private static boolean esAtributoNumerico(String etiqueta, String valor) {
    String l = etiqueta.toLowerCase(Locale.ROOT);

    if (l.equals("despl")) return true;
    if (l.equals("numparam")) return true;
    if (l.equals("param")) return true;
    if (l.equals("tam")) return true;
    if (l.startsWith("modoparam")) return true;

    return valor != null && valor.matches("-?\\d+");
}
    // Sobrescribe el fichero con ESTA tabla.
    public void guardarTS(String ruta) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(ruta))) {
            volcar(bw);
        }
    }

    // Añade ESTA tabla al final de un fichero. 
    public void appendTS(String ruta) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(
                Paths.get(ruta),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND
        )) {
            volcar(bw);
        }
    }
}
