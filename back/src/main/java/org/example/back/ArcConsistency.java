package org.example.back;

import lombok.Data;
import java.util.*;
import java.util.stream.Collectors;

public class ArcConsistency {

    @Data
    public static class Arc {
        private final Cell xi;
        private final Cell xj;

        @Override
        public String toString() {
            return "(" + xi.row + "," + xi.col + ") -> (" + xj.row + "," + xj.col + ")";
        }
    }

    @Data
    public static class Cell {
        private final int row;
        private final int col;
    }

    @Data
    public static class ArcConsistencyResult {
        private Board finalBoard;
        private List<String> steps;
        private List<DomainSnapshot> domainSnapshots;
        private int totalRevisions;
        private int totalIterations;
        private boolean solved;
        private String message;
        private long executionTime;

        public ArcConsistencyResult() {
            this.steps = new ArrayList<>();
            this.domainSnapshots = new ArrayList<>();
            this.totalRevisions = 0;
            this.totalIterations = 0;
            this.executionTime = 0;
        }
    }

    @Data
    public static class DomainSnapshot {
        private int iteration;
        private String description;
        private Map<String, Set<Integer>> domains;

        public DomainSnapshot(int iteration, String description) {
            this.iteration = iteration;
            this.description = description;
            this.domains = new HashMap<>();
        }
    }

    // Main solve method - uses AC-3 + backtracking for complete solution
    public ArcConsistencyResult solve(Board board) {
        long startTime = System.currentTimeMillis();
        
        ArcConsistencyResult result = new ArcConsistencyResult();
        result.finalBoard = copyBoard(board);

        result.steps.add("╔════════════════════════════════════════════════════════════════╗");
        result.steps.add("║        SUDOKU SOLVER WITH ARC CONSISTENCY (AC-3)              ║");
        result.steps.add("╚════════════════════════════════════════════════════════════════╝");
        result.steps.add("");

        result.steps.add("┌─ Step 1: Initializing Domains ─────────────────────────────────┐");
        initializeDomains(result.finalBoard, result);

        int initialEmpty = countEmptyCells(result.finalBoard);
        result.steps.add("│ Initial empty cells: " + initialEmpty);
        result.steps.add("│ Pre-filled cells: " + (81 - initialEmpty));
        result.steps.add("│");
        result.steps.add("│ Domain States:");
        logAllDomains(result.finalBoard, result, "│   ");
        result.steps.add("└────────────────────────────────────────────────────────────────┘");
        result.steps.add("");

        result.domainSnapshots.add(createSnapshot(0, "Initial state", result.finalBoard));

        result.steps.add("┌─ Step 2: Defining Binary Constraint Arcs ──────────────────────┐");
        List<Arc> allArcs = defineArcs();
        result.steps.add("│ Total arcs created: " + allArcs.size());
        result.steps.add("│ Row arcs: 72 per row × 9 = 648");
        result.steps.add("│ Column arcs: 72 per column × 9 = 648");
        result.steps.add("│ Box arcs: 72 per box × 9 = 648");
        result.steps.add("│");
        result.steps.add("│ Arc constraint: For arc (Xi, Xj):");
        result.steps.add("│   - Every value in Xi's domain must have a supporting");
        result.steps.add("│     value in Xj's domain (different from Xi's value)");
        result.steps.add("└────────────────────────────────────────────────────────────────┘");
        result.steps.add("");

        result.steps.add("┌─ Step 3: Applying AC-3 Algorithm ──────────────────────────────┐");
        result.steps.add("│ AC-3: Enforces arc consistency through iterative domain reduction");
        result.steps.add("└────────────────────────────────────────────────────────────────┘");
        result.steps.add("");

        // Apply initial AC-3
        boolean acResult = applyAC3(result.finalBoard, allArcs, result, false);

        result.steps.add("");
        result.steps.add("┌─ Step 4: Checking Solution Status ─────────────────────────────┐");

        if (isBoardComplete(result.finalBoard)) {
            result.solved = true;
            result.message = "Board successfully solved using pure Arc Consistency!";
            result.steps.add("│ ✓ SUCCESS: Board completely solved with AC-3 alone!");
            result.steps.add("│ This puzzle was solvable through constraint propagation only");
            result.steps.add("└────────────────────────────────────────────────────────────────┘");
        } else {
            int remainingEmpty = countEmptyCells(result.finalBoard);
            result.steps.add("│ AC-3 reduced puzzle but did not fully solve it");
            result.steps.add("│ Remaining empty cells: " + remainingEmpty);
            result.steps.add("│");
            result.steps.add("│ Current domain states:");
            logAllDomains(result.finalBoard, result, "│   ");
            result.steps.add("└────────────────────────────────────────────────────────────────┘");
            result.steps.add("");

            result.steps.add("┌─ Step 5: Applying Backtracking Search with AC-3 ───────────────┐");
            result.steps.add("│ Strategy: Depth-first search with constraint propagation");
            result.steps.add("│ Heuristic: Minimum Remaining Values (MRV)");
            result.steps.add("│ Propagation: AC-3 after each assignment");
            result.steps.add("└────────────────────────────────────────────────────────────────┘");
            result.steps.add("");

            boolean searchResult = backtrackWithAC3(result.finalBoard, allArcs, result, 0);

            if (searchResult && isBoardComplete(result.finalBoard)) {
                result.solved = true;
                result.message = "Board solved using AC-3 + Backtracking Search!";
                result.steps.add("");
                result.steps.add("╔════════════════════════════════════════════════════════════════╗");
                result.steps.add("║  ✓ SUCCESS: Board solved with AC-3 + Backtracking!            ║");
                result.steps.add("╚════════════════════════════════════════════════════════════════╝");
            } else {
                result.solved = false;
                result.message = "Unable to solve the board - may be invalid or unsolvable";
                result.steps.add("");
                result.steps.add("╔════════════════════════════════════════════════════════════════╗");
                result.steps.add("║  ✗ FAILED: Could not find valid solution                      ║");
                result.steps.add("╚════════════════════════════════════════════════════════════════╝");
            }
        }

        result.steps.add("");
        result.steps.add("╔════════════════════════════════════════════════════════════════╗");
        result.steps.add("║                    FINAL STATISTICS                            ║");
        result.steps.add("╠════════════════════════════════════════════════════════════════╣");
        result.steps.add("║  Total AC-3 iterations: " + String.format("%-42s", result.totalIterations) + "║");
        result.steps.add("║  Total arc revisions: " + String.format("%-44s", result.totalRevisions) + "║");
        result.steps.add("║  Final status: " + String.format("%-49s", (result.solved ? "SOLVED ✓" : "UNSOLVED ✗")) + "║");
        
        long endTime = System.currentTimeMillis();
        result.executionTime = endTime - startTime;
        result.steps.add("║  Execution time: " + String.format("%-45s", result.executionTime + " ms") + "║");
        result.steps.add("╚════════════════════════════════════════════════════════════════╝");

        return result;
    }

    // Apply AC-3 algorithm with detailed logging
    private boolean applyAC3(Board board, List<Arc> allArcs, ArcConsistencyResult result, boolean isBacktracking) {
        int iteration = 1;
        boolean madeProgress = true;
        String prefix = isBacktracking ? "    │ " : "";

        while (madeProgress && iteration <= 50) {
            result.totalIterations++;
            result.steps.add(prefix + "┌─ Iteration " + result.totalIterations + " ─────────────────────────────────────────────────┐");

            Queue<Arc> queue = new LinkedList<>(allArcs);
            result.steps.add(prefix + "│ Initial queue size: " + queue.size() + " arcs");

            int revisionsThisIteration = 0;
            boolean anyRevision = false;
            int arcsProcessed = 0;

            while (!queue.isEmpty()) {
                Arc arc = queue.poll();
                arcsProcessed++;

                // Get domain before revision
                Set<Integer> domainBefore = getDomain(board, arc.xi);

                if (revise(board, arc)) {
                    anyRevision = true;
                    revisionsThisIteration++;
                    result.totalRevisions++;

                    // Get domain after revision
                    Set<Integer> domainAfter = getDomain(board, arc.xi);
                    Set<Integer> removed = new HashSet<>(domainBefore);
                    removed.removeAll(domainAfter);

                    result.steps.add(prefix + "│");
                    result.steps.add(prefix + "│ ► Arc Revision #" + revisionsThisIteration);
                    result.steps.add(prefix + "│   Arc: " + arc);
                    result.steps.add(prefix + "│   Cell (" + arc.xi.row + "," + arc.xi.col + ") domain changed:");
                    result.steps.add(prefix + "│     Before: " + domainBefore);
                    result.steps.add(prefix + "│     After:  " + domainAfter);
                    result.steps.add(prefix + "│     Removed: " + removed);

                    // Check for domain wipeout
                    if (isDomainEmpty(board, arc.xi)) {
                        result.steps.add(prefix + "│   ⚠ DOMAIN WIPEOUT! Cell has no valid values - inconsistent!");
                        result.steps.add(prefix + "└────────────────────────────────────────────────────────────┘");
                        return false;
                    }

                    // Add neighbors back to queue
                    List<Arc> neighbors = getNeighborArcs(arc.xi, allArcs);
                    result.steps.add(prefix + "│   Adding " + neighbors.size() + " neighbor arcs back to queue:");
                    for (Arc neighbor : neighbors) {
                        if (!neighbor.equals(arc)) {
                            queue.add(neighbor);
                            result.steps.add(prefix + "│     + " + neighbor);
                        }
                    }
                }
            }

            result.steps.add(prefix + "│");
            result.steps.add(prefix + "│ Summary:");
            result.steps.add(prefix + "│   - Arcs processed: " + arcsProcessed);
            result.steps.add(prefix + "│   - Revisions made: " + revisionsThisIteration);

            int assignmentsMade = updateGridFromDomains(board);
            result.steps.add(prefix + "│   - Cells assigned (singleton domains): " + assignmentsMade);

            if (assignmentsMade > 0) {
                result.steps.add(prefix + "│");
                result.steps.add(prefix + "│   Newly assigned cells:");
                for (int i = 0; i < 9; i++) {
                    for (int j = 0; j < 9; j++) {
                        Set<Integer> domain = getDomain(board, new Cell(i, j));
                        if (domain.size() == 1 && board.grid[i][j] != 0) {
                            result.steps.add(prefix + "│     Cell (" + i + "," + j + ") = " + board.grid[i][j]);
                        }
                    }
                }
            }

            int emptyCells = countEmptyCells(board);
            result.steps.add(prefix + "│   - Remaining empty cells: " + emptyCells);

            result.domainSnapshots.add(createSnapshot(result.totalIterations,
                    "Iteration " + result.totalIterations, board));

            if (!anyRevision) {
                result.steps.add(prefix + "│");
                result.steps.add(prefix + "│ ✓ CONVERGED: No more domain reductions possible");
                madeProgress = false;
            }

            result.steps.add(prefix + "└────────────────────────────────────────────────────────────┘");

            iteration++;
        }

        return true;
    }

    // Backtracking search with AC-3
    private boolean backtrackWithAC3(Board board, List<Arc> allArcs, ArcConsistencyResult result, int depth) {
        if (depth > 100) return false;

        if (isBoardComplete(board)) return true;

        Cell cell = selectMRVCell(board);
        if (cell == null) return isBoardComplete(board);

        String indent = "  ".repeat(depth);
        result.steps.add("");
        result.steps.add(indent + "┌─ Backtrack Depth " + depth + " ──────────────────────────────────────┐");
        result.steps.add(indent + "│ Selected cell: (" + cell.row + "," + cell.col + ") [MRV heuristic]");

        List<Integer> domain = new ArrayList<>();
        for (int num = 0; num < 9; num++) {
            if (board.domains[cell.row][cell.col][num]) {
                domain.add(num + 1);
            }
        }

        result.steps.add(indent + "│ Domain size: " + domain.size());
        result.steps.add(indent + "│ Possible values: " + domain);
        result.steps.add(indent + "└─────────────────────────────────────────────────────────────┘");

        for (int i = 0; i < domain.size(); i++) {
            int value = domain.get(i);
            result.steps.add(indent + "  ┌─ Trying value " + value + " (" + (i+1) + "/" + domain.size() + ") ────────────────────────┐");
            result.steps.add(indent + "  │ Assigning (" + cell.row + "," + cell.col + ") = " + value);

            Board backup = copyBoardWithDomains(board);

            board.grid[cell.row][cell.col] = value;
            for (int num = 0; num < 9; num++) {
                board.domains[cell.row][cell.col][num] = (num == value - 1);
            }

            result.steps.add(indent + "  │ Applying AC-3 to propagate constraints...");
            int prevRevisions = result.totalRevisions;
            boolean consistent = applyAC3(board, allArcs, result, true);
            int newRevisions = result.totalRevisions - prevRevisions;

            if (consistent) {
                result.steps.add(indent + "  │ ✓ Assignment is consistent!");
                result.steps.add(indent + "  │   AC-3 made " + newRevisions + " revisions");
                result.steps.add(indent + "  │   Recursing to next cell...");
                result.steps.add(indent + "  └──────────────────────────────────────────────────┘");

                if (backtrackWithAC3(board, allArcs, result, depth + 1)) {
                    return true;
                }
                result.steps.add(indent + "  ✗ Dead end reached, backtracking...");
            } else {
                result.steps.add(indent + "  │ ✗ Assignment causes inconsistency!");
                result.steps.add(indent + "  │   Domain wipeout detected during AC-3");
                result.steps.add(indent + "  │   Backtracking...");
                result.steps.add(indent + "  └──────────────────────────────────────────────────┘");
            }

            restoreBoard(board, backup);
            result.steps.add(indent + "  Board state restored, trying next value...");
        }

        result.steps.add(indent + "✗ All values failed for cell (" + cell.row + "," + cell.col + "), backtracking further...");
        return false;
    }

    // Get domain as set
    private Set<Integer> getDomain(Board board, Cell cell) {
        Set<Integer> domain = new TreeSet<>();
        for (int num = 0; num < 9; num++) {
            if (board.domains[cell.row][cell.col][num]) {
                domain.add(num + 1);
            }
        }
        return domain;
    }

    // Log all domains
    private void logAllDomains(Board board, ArcConsistencyResult result, String prefix) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Set<Integer> domain = getDomain(board, new Cell(i, j));
                if (board.grid[i][j] == 0 && domain.size() > 1) {
                    result.steps.add(prefix + "Cell (" + i + "," + j + "): " + domain);
                }
            }
        }
    }

    // Select cell with minimum remaining values
    private Cell selectMRVCell(Board board) {
        int minSize = 10;
        Cell best = null;

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.grid[i][j] != 0) continue;

                int domainSize = 0;
                for (int num = 0; num < 9; num++) {
                    if (board.domains[i][j][num]) domainSize++;
                }

                if (domainSize > 0 && domainSize < minSize) {
                    minSize = domainSize;
                    best = new Cell(i, j);
                }
            }
        }

        return best;
    }

    private boolean isDomainEmpty(Board board, Cell cell) {
        if (board.grid[cell.row][cell.col] != 0) return false;

        for (int num = 0; num < 9; num++) {
            if (board.domains[cell.row][cell.col][num]) return false;
        }
        return true;
    }

    private void initializeDomains(Board board, ArcConsistencyResult result) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int val = board.grid[i][j];
                if (val != 0) {
                    for (int num = 0; num < 9; num++) {
                        board.domains[i][j][num] = (num == val - 1);
                    }
                } else {
                    for (int num = 0; num < 9; num++) {
                        board.domains[i][j][num] = true;
                    }
                }
            }
        }

        result.steps.add("│ Applying initial constraint propagation...");
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.grid[i][j] == 0) {
                    Set<Integer> before = getDomain(board, new Cell(i, j));
                    reduceInitialDomain(board, i, j);
                    Set<Integer> after = getDomain(board, new Cell(i, j));
                    Set<Integer> removed = new HashSet<>(before);
                    removed.removeAll(after);
                    if (!removed.isEmpty()) {
                        result.steps.add("│   Cell (" + i + "," + j + "): " + before + " → " + after + " (removed: " + removed + ")");
                    }
                }
            }
        }
    }

    private void reduceInitialDomain(Board board, int row, int col) {
        for (int j = 0; j < 9; j++) {
            int val = board.grid[row][j];
            if (val != 0) board.domains[row][col][val - 1] = false;
        }

        for (int i = 0; i < 9; i++) {
            int val = board.grid[i][col];
            if (val != 0) board.domains[row][col][val - 1] = false;
        }

        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = startRow; i < startRow + 3; i++) {
            for (int j = startCol; j < startCol + 3; j++) {
                int val = board.grid[i][j];
                if (val != 0) board.domains[row][col][val - 1] = false;
            }
        }
    }

    private List<Arc> defineArcs() {
        List<Arc> arcs = new ArrayList<>();

        for (int row = 0; row < 9; row++) {
            for (int col1 = 0; col1 < 9; col1++) {
                for (int col2 = 0; col2 < 9; col2++) {
                    if (col1 != col2) {
                        arcs.add(new Arc(new Cell(row, col1), new Cell(row, col2)));
                    }
                }
            }
        }

        for (int col = 0; col < 9; col++) {
            for (int row1 = 0; row1 < 9; row1++) {
                for (int row2 = 0; row2 < 9; row2++) {
                    if (row1 != row2) {
                        arcs.add(new Arc(new Cell(row1, col), new Cell(row2, col)));
                    }
                }
            }
        }

        for (int box = 0; box < 9; box++) {
            int startRow = (box / 3) * 3;
            int startCol = (box % 3) * 3;

            List<Cell> boxCells = new ArrayList<>();
            for (int i = startRow; i < startRow + 3; i++) {
                for (int j = startCol; j < startCol + 3; j++) {
                    boxCells.add(new Cell(i, j));
                }
            }

            for (int i = 0; i < boxCells.size(); i++) {
                for (int j = 0; j < boxCells.size(); j++) {
                    if (i != j) {
                        arcs.add(new Arc(boxCells.get(i), boxCells.get(j)));
                    }
                }
            }
        }

        return arcs;
    }

    private boolean revise(Board board, Arc arc) {
        boolean revised = false;
        Cell xi = arc.xi;
        Cell xj = arc.xj;

        for (int val = 0; val < 9; val++) {
            if (!board.domains[xi.row][xi.col][val]) continue;

            boolean hasSupport = false;
            for (int valJ = 0; valJ < 9; valJ++) {
                if (board.domains[xj.row][xj.col][valJ] && val != valJ) {
                    hasSupport = true;
                    break;
                }
            }

            if (!hasSupport) {
                board.domains[xi.row][xi.col][val] = false;
                revised = true;
            }
        }

        return revised;
    }

    private List<Arc> getNeighborArcs(Cell xi, List<Arc> allArcs) {
        List<Arc> neighbors = new ArrayList<>();
        for (Arc arc : allArcs) {
            if (arc.xj.row == xi.row && arc.xj.col == xi.col) {
                neighbors.add(arc);
            }
        }
        return neighbors;
    }

    private int updateGridFromDomains(Board board) {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.grid[i][j] == 0) {
                    int domainSize = 0;
                    int singletonValue = -1;

                    for (int num = 0; num < 9; num++) {
                        if (board.domains[i][j][num]) {
                            domainSize++;
                            singletonValue = num + 1;
                        }
                    }

                    if (domainSize == 1) {
                        board.grid[i][j] = singletonValue;
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private boolean isBoardComplete(Board board) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.grid[i][j] == 0) return false;
            }
        }
        return true;
    }

    private int countEmptyCells(Board board) {
        int count = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (board.grid[i][j] == 0) count++;
            }
        }
        return count;
    }

    private DomainSnapshot createSnapshot(int iteration, String description, Board board) {
        DomainSnapshot snapshot = new DomainSnapshot(iteration, description);

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Set<Integer> domain = new HashSet<>();
                for (int num = 0; num < 9; num++) {
                    if (board.domains[i][j][num]) {
                        domain.add(num + 1);
                    }
                }
                snapshot.domains.put(i + "," + j, domain);
            }
        }

        return snapshot;
    }

    private Board copyBoard(Board original) {
        Board copy = new Board();
        for (int i = 0; i < 9; i++) {
            System.arraycopy(original.grid[i], 0, copy.grid[i], 0, 9);
        }
        return copy;
    }

    private Board copyBoardWithDomains(Board original) {
        Board copy = new Board();
        for (int i = 0; i < 9; i++) {
            System.arraycopy(original.grid[i], 0, copy.grid[i], 0, 9);
            for (int j = 0; j < 9; j++) {
                System.arraycopy(original.domains[i][j], 0, copy.domains[i][j], 0, 9);
            }
        }
        return copy;
    }

    private void restoreBoard(Board target, Board backup) {
        for (int i = 0; i < 9; i++) {
            System.arraycopy(backup.grid[i], 0, target.grid[i], 0, 9);
            for (int j = 0; j < 9; j++) {
                System.arraycopy(backup.domains[i][j], 0, target.domains[i][j], 0, 9);
            }
        }
    }
}