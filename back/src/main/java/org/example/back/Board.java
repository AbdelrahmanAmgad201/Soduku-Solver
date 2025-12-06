package org.example.back;

import lombok.Data;

@Data
public class Board {
    public int[][] grid = new  int[9][9];
    boolean[][][] domains = new boolean[9][9][9];
}
