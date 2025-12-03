package org.example.backend;

public class BacktrackSolver {

    public static Board solve(Board board) {
        if (!Validator.isValidBoard(board)) {
            return null;
        }

        Board workingBoard = board.copy();

        ArcConsistency.ACResult acResult = ArcConsistency.applyAC3(workingBoard);
        if (!acResult.consistent) {
            return null;
        }

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (acResult.cells[i][j].hasSingletonDomain()) {
                    workingBoard.setCell(i, j, acResult.cells[i][j].getSingletonValue());
                }
            }
        }

        if (isSolved(workingBoard)) {
            return workingBoard;
        }

        return backtrack(workingBoard);
    }

    private static Board backtrack(Board board) {
        int[] cell = findEmptyCell(board);
        if (cell == null) {
            return board;
        }

        int row = cell[0];
        int col = cell[1];

        for (int num = 1; num <= 9; num++) {
            if (Validator.canPlace(board, row, col, num)) {
                board.setCell(row, col, num);

                Board result = backtrack(board);
                if (result != null) {
                    return result;
                }

                board.setCell(row, col, 0);
            }
        }

        return null;
    }

    private static int[] findEmptyCell(Board board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.isEmpty(i, j)) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

    private static boolean isSolved(Board board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.isEmpty(i, j)) {
                    return false;
                }
            }
        }
        return true;
    }
}
