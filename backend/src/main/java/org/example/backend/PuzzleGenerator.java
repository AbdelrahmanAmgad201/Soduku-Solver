package org.example.backend;

import java.util.Random;

public class PuzzleGenerator {
    private static final Random random = new Random();

    public static Board generate(int numClues) {
        Board board = new Board();

        fillDiagonalBoxes(board);

        fillRemaining(board, 0, 3);

        removeDigits(board, 81 - numClues);

        return board;
    }

    private static void fillDiagonalBoxes(Board board) {
        for (int box = 0; box < 3; box++) {
            fillBox(board, box * 3, box * 3);
        }
    }

    private static void fillBox(Board board, int row, int col) {
        boolean[] used = new boolean[10];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int num;
                do {
                    num = random.nextInt(9) + 1;
                } while (used[num]);

                used[num] = true;
                board.setCell(row + i, col + j, num);
            }
        }
    }

    private static boolean fillRemaining(Board board, int i, int j) {
        if (j >= 9 && i < 8) {
            i++;
            j = 0;
        }
        if (i >= 9 && j >= 9) {
            return true;
        }

        if (i < 3) {
            if (j < 3) j = 3;
        } else if (i < 6) {
            if (j == (int)(i / 3) * 3) j += 3;
        } else {
            if (j == 6) {
                i++;
                j = 0;
                if (i >= 9) return true;
            }
        }

        for (int num = 1; num <= 9; num++) {
            if (Validator.canPlace(board, i, j, num)) {
                board.setCell(i, j, num);
                if (fillRemaining(board, i, j + 1)) {
                    return true;
                }
                board.setCell(i, j, 0);
            }
        }
        return false;
    }

    private static void removeDigits(Board board, int count) {
        while (count > 0) {
            int row = random.nextInt(9);
            int col = random.nextInt(9);

            if (!board.isEmpty(row, col)) {
                int backup = board.getCell(row, col);
                board.setCell(row, col, 0);

                Board copy = board.copy();
                if (BacktrackSolver.solve(copy) == null) {
                    board.setCell(row, col, backup);
                } else {
                    count--;
                }
            }
        }
    }
}
