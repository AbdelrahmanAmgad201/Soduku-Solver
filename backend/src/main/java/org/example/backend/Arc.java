package org.example.backend;

public class Arc {
    private final Cell xi;
    private final Cell xj;

    public Arc(Cell xi, Cell xj) {
        this.xi = xi;
        this.xj = xj;
    }

    public Cell getXi() { return xi; }
    public Cell getXj() { return xj; }
}
