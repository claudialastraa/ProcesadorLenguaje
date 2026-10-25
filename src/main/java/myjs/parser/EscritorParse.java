package main.java.myjs.parser;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public final class EscritorParse {
    private EscritorParse(){}

    // Formato VASt: "ascendente r1 r2 r3 ..."
    public static void escribirAscendente(String path, List<Integer> reducciones) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            bw.write("ascendente");
            for (int r : reducciones) bw.write(" " + r);
            bw.newLine();
        }
    }
}
