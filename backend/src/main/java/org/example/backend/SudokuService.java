package org.example.backend;

public class SudokuService {

    public static class SolveResult {
        public Board solution;
        public ArcConsistency.ACResult acResult;
        public boolean solvable;
        public String message;

        public SolveResult(Board solution, ArcConsistency.ACResult acResult, boolean solvable, String message) {
            this.solution = solution;
            this.acResult = acResult;
            this.solvable = solvable;
            this.message = message;
        }
    }

    public SolveResult solve(Board board) {
        if (!Validator.isValidBoard(board)) {
            return new SolveResult(null, null, false, "Invalid board: Constraint violations detected");
        }

        ArcConsistency.ACResult acResult = ArcConsistency.applyAC3(board.copy());

        if (!acResult.consistent) {
            return new SolveResult(null, acResult, false, "Puzzle is unsolvable: Arc consistency failed");
        }

        Board solution = BacktrackSolver.solve(board);

        if (solution == null) {
            return new SolveResult(null, acResult, false, "Puzzle is unsolvable: No valid solution found");
        }

        return new SolveResult(solution, acResult, true, "Puzzle solved successfully");
    }

    public Board generate(int difficulty) {
        int numClues;
        switch (difficulty) {
            case 1: numClues = 36; break; // Easy
            case 2: numClues = 30; break; // Medium
            case 3: numClues = 25; break; // Hard
            default: numClues = 30;
        }

        return PuzzleGenerator.generate(numClues);
    }

    public boolean validate(Board board) {
        return Validator.isValidBoard(board);
    }
}