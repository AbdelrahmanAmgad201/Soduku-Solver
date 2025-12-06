package org.example.back;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sudoku")
@CrossOrigin(origins = "http://localhost:5173")
public class SudokuController {

    private final Backtrack backtrack = new Backtrack();
    private final ArcConsistency arcConsistency = new ArcConsistency();

    // 1. Validate entire board
    @PostMapping("/validate")
    public ValidationResponse validateBoard(@RequestBody Board board) {
        boolean valid = backtrack.validateBoard(board);
        return new ValidationResponse(valid, valid ? "Board is valid" : "Board has conflicts");
    }

    // 2. Validate after a move at (row, col)
    @PostMapping("/validate-move")
    public ValidationResponse validateMove(@RequestBody MoveRequest request) {
        boolean valid = backtrack.validateCell(request.board, request.row, request.col);
        return new ValidationResponse(valid,
                valid ? "Move is valid" : "Move creates a conflict");
    }

    // 3. Generate a puzzle with specified difficulty
    @PostMapping("/generate")
    public GenerateResponse generatePuzzle(@RequestBody GenerateRequest request) {
        Board board = new Board();

        // Start with empty board
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                board.grid[i][j] = 0;
            }
        }

        boolean success = backtrack.createPuzzle(board, request.emptyCells);

        if (success) {
            return new GenerateResponse(true, "Puzzle generated", board);
        } else {
            return new GenerateResponse(false, "Failed to generate puzzle", null);
        }
    }

    // 4. Solve board using backtracking
    @PostMapping("/solve")
    public SolveResponse solveBoard(@RequestBody Board board) {
        Board copy = copyBoard(board);
        boolean solved = backtrack.solveBoard(copy);

        if (solved) {
            return new SolveResponse(true, "Board solved", copy);
        } else {
            return new SolveResponse(false, "No solution exists", null);
        }
    }

    @PostMapping("/solve-arc-consistency")
    public ArcConsistency.ArcConsistencyResult solveWithArcConsistency(@RequestBody Board board) {
        return arcConsistency.solve(board);
    }

    // Helper: Copy board
    private Board copyBoard(Board original) {
        Board copy = new Board();
        for (int i = 0; i < 9; i++) {
            System.arraycopy(original.grid[i], 0, copy.grid[i], 0, 9);
        }
        return copy;
    }

    // Request/Response DTOs
    @Data
    public static class MoveRequest {
        private Board board;
        private int row;
        private int col;
    }

    @Data
    public static class GenerateRequest {
        private int emptyCells = 40; // Default difficulty
    }

    @Data
    public static class ValidationResponse {
        private final boolean valid;
        private final String message;
    }

    @Data
    public static class GenerateResponse {
        private final boolean success;
        private final String message;
        private final Board board;
    }

    @Data
    public static class SolveResponse {
        private final boolean success;
        private final String message;
        private final Board board;
    }
}