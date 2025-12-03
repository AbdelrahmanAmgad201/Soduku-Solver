package org.example.backend;

import java.util.HashSet;
import java.util.Set;

public class Cell {
    private final int row;
    private final int col;
    private Set<Integer> domain;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.domain = new HashSet<>();
        for (int i = 1; i <= 9; i++) {
            domain.add(i);
        }
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public Set<Integer> getDomain() { return domain; }

    public void setDomain(Set<Integer> domain) {
        this.domain = new HashSet<>(domain);
    }

    public void removeFromDomain(int value) {
        domain.remove(value);
    }

    public boolean hasSingletonDomain() {
        return domain.size() == 1;
    }

    public int getSingletonValue() {
        return domain.iterator().next();
    }
}
