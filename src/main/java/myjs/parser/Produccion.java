package main.java.myjs.parser;

import java.util.List;

public record Produccion(int num, String lhs, List<String> rhs) {
    public int rhsLen() { return rhs.size(); }
}
