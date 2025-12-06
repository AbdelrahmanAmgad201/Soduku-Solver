package org.example.back;

import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Random;

@Service
public class Backtrack {

    public boolean validateBoard(Board board) {
        HashSet<Integer>[] rows = new HashSet[9];
        HashSet<Integer>[] cols = new HashSet[9];
        HashSet<Integer>[] boxes = new HashSet[9];

        for (int i = 0; i < 9; i++) {
            rows[i] = new HashSet<>();
            cols[i] = new HashSet<>();
            boxes[i] = new HashSet<>();
        }

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board.grid[i][j];
                if (val == 0) continue;

                if (!rows[i].add(val)) return false;
                if (!cols[j].add(val)) return false;

                int boxIndex = (i / 3) * 3 + (j / 3);
                if (!boxes[boxIndex].add(val)) return false;
            }
        }
        return true;
    }

    public boolean validateCell(Board board, int row, int col) {
        int val = board.grid[row][col];
        if (val == 0) return true;

        // Check row
        for (int j = 0; j < 9; j++) {
            if (j != col && board.grid[row][j] == val) return false;
        }

        // Check column
        for (int i = 0; i < 9; i++) {
            if (i != row && board.grid[i][col] == val) return false;
        }

        // Check 3x3 box
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                if ((i != row || j != col) && board.grid[i][j] == val) return false;
            }
        }

        return true;
    }

    public boolean solveBoard(Board board) {
        initializeDomains(board);
        return solve(board);
    }

    public boolean createPuzzle(Board board, int x) {
        if (!solveBoard(board)) return false;

        Random rand = new Random();
        int removed = 0;

        while (removed < x) {
            int row = rand.nextInt(9);
            int col = rand.nextInt(9);

            if (board.grid[row][col] != 0) {
                board.grid[row][col] = 0;
                removed++;
            }
        }

        initializeDomains(board);
        return true;
    }

    private void initializeDomains(Board board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board.grid[i][j];
                if (val == 0) {
                    for (int num = 0; num < 9; num++) {
                        board.domains[i][j][num] = true;
                    }
                    pruneInitialDomains(board, i, j);
                } else {
                    for (int num = 0; num < 9; num++) {
                        board.domains[i][j][num] = (num == val - 1);
                    }
                }
            }
        }
    }

    private void pruneInitialDomains(Board board, int row, int col) {
        // Check row
        for (int j = 0; j < 9; j++) {
            int val = board.grid[row][j];
            if (val != 0) board.domains[row][col][val - 1] = false;
        }

        // Check column
        for (int i = 0; i < 9; i++) {
            int val = board.grid[i][col];
            if (val != 0) board.domains[row][col][val - 1] = false;
        }

        // Check 3x3 box
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                int val = board.grid[i][j];
                if (val != 0) board.domains[row][col][val - 1] = false;
            }
        }
    }

    private boolean solve(Board board) {
        int minCount = 10;
        int bestRow = -1, bestCol = -1;

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.grid[i][j] != 0) continue;

                int count = 0;
                for (int num = 0; num < 9; num++) {
                    if (board.domains[i][j][num]) count++;
                }

                if (count < minCount) {
                    minCount = count;
                    bestRow = i;
                    bestCol = j;
                }
            }
        }

        if (bestRow == -1) return true;

        // Try each value in domain
        for (int num = 0; num < 9; num++) {
            if (!board.domains[bestRow][bestCol][num]) continue;

            // Assign value
            board.grid[bestRow][bestCol] = num + 1;
            boolean[][][] backup = copyDomains(board.domains);

            // Forward check
            forwardCheck(board, bestRow, bestCol, num + 1);

            // Recurse
            if (solve(board)) return true;

            // Backtrack
            board.grid[bestRow][bestCol] = 0;
            board.domains = backup;
        }

        return false;
    }

    private void forwardCheck(Board board, int row, int col, int val) {
        int idx = val - 1;

        // Remove from row
        for (int j = 0; j < 9; j++) {
            if (j != col) board.domains[row][j][idx] = false;
        }

        // Remove from column
        for (int i = 0; i < 9; i++) {
            if (i != row) board.domains[i][col][idx] = false;
        }

        // Remove from 3x3 box
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                if (i != row || j != col) board.domains[i][j][idx] = false;
            }
        }

        for (int n = 0; n < 9; n++) {
            board.domains[row][col][n] = (n == idx);
        }
    }

    // Helper: Deep copy domains
    private boolean[][][] copyDomains(boolean[][][] domains) {
        boolean[][][] copy = new boolean[9][9][9];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                System.arraycopy(domains[i][j], 0, copy[i][j], 0, 9);
            }
        }
        return copy;
    }
}