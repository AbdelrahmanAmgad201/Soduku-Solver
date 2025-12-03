package org.example.backend;

import java.util.HashSet;
import java.util.Set;

public class Validator {

    public static boolean isValidBoard(Board board) {
        for (int i = 0; i < 9; i++) {
            if (!isValidRow(board, i) || !isValidColumn(board, i)) {
                return false;
            }
        }

        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                if (!isValidBox(board, boxRow * 3, boxCol * 3)) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean isValidRow(Board board, int row) {
        Set<Integer> seen = new HashSet<>();
        for (int col = 0; col < 9; col++) {
            int val = board.getCell(row, col);
            if (val != 0) {
                if (seen.contains(val)) return false;
                seen.add(val);
            }
        }
        return true;
    }

    private static boolean isValidColumn(Board board, int col) {
        Set<Integer> seen = new HashSet<>();
        for (int row = 0; row < 9; row++) {
            int val = board.getCell(row, col);
            if (val != 0) {
                if (seen.contains(val)) return false;
                seen.add(val);
            }
        }
        return true;
    }

    private static boolean isValidBox(Board board, int startRow, int startCol) {
        Set<Integer> seen = new HashSet<>();
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                int val = board.getCell(r, c);
                if (val != 0) {
                    if (seen.contains(val)) return false;
                    seen.add(val);
                }
            }
        }
        return true;
    }

    public static boolean canPlace(Board board, int row, int col, int num) {
        for (int c = 0; c < 9; c++) {
            if (board.getCell(row, c) == num) return false;
        }

        for (int r = 0; r < 9; r++) {
            if (board.getCell(r, col) == num) return false;
        }

        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if (board.getCell(r, c) == num) return false;
            }
        }

        return true;
    }
}