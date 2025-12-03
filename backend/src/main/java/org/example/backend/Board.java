package org.example.backend;

public class Board {
    private int[][] grid;

    public Board() {
        this.grid = new int[9][9];
    }

    public Board(int[][] grid) {
        this.grid = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(grid[i], 0, this.grid[i], 0, 9);
        }
    }

    public int[][] getGrid() {
        return grid;
    }

    public int getCell(int row, int col) {
        return grid[row][col];
    }

    public void setCell(int row, int col, int value) {
        grid[row][col] = value;
    }

    public Board copy() {
        return new Board(this.grid);
    }

    public boolean isEmpty(int row, int col) {
        return grid[row][col] == 0;
    }

    public int countEmptyCells() {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (grid[i][j] == 0) count++;
            }
        }
        return count;
    }
}