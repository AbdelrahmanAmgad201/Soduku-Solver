package org.example.backend;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sudoku")
@CrossOrigin(origins = "*")
public class SodukuController {

    private final SudokuService sudokuService = new SudokuService();

    /**
     * POST /api/sudoku/solve
     * Solves a Sudoku puzzle using AC-3 + Backtracking
     *
     * Request Body: { "grid": [[0,3,0,...], ...] }
     * Response: { "solution": [[5,3,4,...], ...], "solvable": true, "message": "...",
     *             "arcConsistencySteps": [...], "domains": [...] }
     */
    @PostMapping("/solve")
    public ResponseEntity<SolveResponse> solve(@RequestBody BoardDTO boardDTO) {
        try {
            Board board = new Board(boardDTO.getGrid());
            SudokuService.SolveResult result = sudokuService.solve(board);

            int[][] solutionGrid = null;
            DomainInfo[][] domains = null;

            if (result.solution != null) {
                solutionGrid = result.solution.getGrid();
            }

            if (result.acResult != null && result.acResult.cells != null) {
                domains = convertCellsToDomainInfo(result.acResult.cells);
            }

            SolveResponse response = new SolveResponse(
                    solutionGrid,
                    result.solvable,
                    result.message,
                    result.acResult != null ? result.acResult.steps : null,
                    domains
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            SolveResponse errorResponse = new SolveResponse(
                    null, false, "Error: " + e.getMessage(), null, null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /api/sudoku/generate
     * Generates a random Sudoku puzzle
     *
     * Request Body: { "difficulty": 2 }  // 1=Easy, 2=Medium, 3=Hard
     * Response: { "grid": [[5,0,0,...], ...] }
     */
    @PostMapping("/generate")
    public ResponseEntity<BoardDTO> generate(@RequestBody GenerateRequest request) {
        try {
            Board board = sudokuService.generate(request.getDifficulty());
            BoardDTO response = new BoardDTO(board.getGrid());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * POST /api/sudoku/validate
     * Validates if a board configuration is valid (no constraint violations)
     *
     * Request Body: { "grid": [[5,3,0,...], ...] }
     * Response: { "valid": true, "message": "Board is valid" }
     */
    @PostMapping("/validate")
    public ResponseEntity<ValidationResponse> validate(@RequestBody BoardDTO boardDTO) {
        try {
            Board board = new Board(boardDTO.getGrid());
            boolean isValid = sudokuService.validate(board);

            ValidationResponse response = new ValidationResponse(
                    isValid,
                    isValid ? "Board is valid" : "Board has constraint violations"
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ValidationResponse errorResponse = new ValidationResponse(
                    false, "Error: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /api/sudoku/arc-consistency
     * Applies AC-3 algorithm and returns domain information
     *
     * Request Body: { "grid": [[5,0,0,...], ...] }
     * Response: { "domains": [...], "steps": [...], "consistent": true }
     */
    @PostMapping("/arc-consistency")
    public ResponseEntity<ArcConsistencyResponse> applyArcConsistency(@RequestBody BoardDTO boardDTO) {
        try {
            Board board = new Board(boardDTO.getGrid());
            ArcConsistency.ACResult result = ArcConsistency.applyAC3(board);

            DomainInfo[][] domains = convertCellsToDomainInfo(result.cells);

            ArcConsistencyResponse response = new ArcConsistencyResponse(
                    domains,
                    result.steps,
                    result.consistent
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * GET /api/sudoku/health
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Sudoku API is running");
    }

    // Helper method to convert Cell[][] to DomainInfo[][]
    private DomainInfo[][] convertCellsToDomainInfo(Cell[][] cells) {
        DomainInfo[][] domains = new DomainInfo[9][9];
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                domains[i][j] = new DomainInfo(
                        cells[i][j].getRow(),
                        cells[i][j].getCol(),
                        cells[i][j].getDomain()
                );
            }
        }
        return domains;
    }
}
