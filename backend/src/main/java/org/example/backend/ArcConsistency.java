package org.example.backend;

import java.util.*;

public class ArcConsistency {

    public static class ACResult {
        public Cell[][] cells;
        public List<String> steps;
        public boolean consistent;

        public ACResult(Cell[][] cells, List<String> steps, boolean consistent) {
            this.cells = cells;
            this.steps = steps;
            this.consistent = consistent;
        }
    }

    public static ACResult applyAC3(Board board) {
        Cell[][] cells = initializeCells(board);
        List<String> steps = new ArrayList<>();

        steps.add("=== Starting Arc Consistency (AC-3) ===");
        steps.add("Initial domain reduction based on pre-filled cells...");

        Queue<Arc> queue = new LinkedList<>();
        initializeArcs(cells, queue);

        steps.add("Created " + queue.size() + " arcs for all constraints");
        steps.add("\n=== Processing Arcs ===");

        int iteration = 0;
        while (!queue.isEmpty()) {
            Arc arc = queue.poll();
            iteration++;

            if (revise(cells, arc, steps, iteration)) {
                Cell xi = arc.getXi();

                if (xi.getDomain().isEmpty()) {
                    steps.add("INCONSISTENCY DETECTED: Cell (" + xi.getRow() + "," + xi.getCol() + ") has empty domain!");
                    return new ACResult(cells, steps, false);
                }

                addNeighborArcs(cells, xi, queue);
            }
        }

        steps.add("\n=== Arc Consistency Complete ===");
        steps.add("Total revisions: " + iteration);

        Board resultBoard = updateBoardFromDomains(board, cells, steps);

        return new ACResult(cells, steps, true);
    }

    private static Cell[][] initializeCells(Board board) {
        Cell[][] cells = new Cell[9][9];

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cells[i][j] = new Cell(i, j);

                int value = board.getCell(i, j);
                if (value != 0) {
                    Set<Integer> singletonDomain = new HashSet<>();
                    singletonDomain.add(value);
                    cells[i][j].setDomain(singletonDomain);
                } else {
                    Set<Integer> domain = new HashSet<>();
                    for (int num = 1; num <= 9; num++) {
                        if (Validator.canPlace(board, i, j, num)) {
                            domain.add(num);
                        }
                    }
                    cells[i][j].setDomain(domain);
                }
            }
        }

        return cells;
    }

    private static void initializeArcs(Cell[][] cells, Queue<Arc> queue) {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Cell current = cells[i][j];

                for (int k = 0; k < 9; k++) {
                    if (k != j) queue.add(new Arc(current, cells[i][k]));
                    if (k != i) queue.add(new Arc(current, cells[k][j]));
                }

                int boxRow = (i / 3) * 3;
                int boxCol = (j / 3) * 3;
                for (int r = boxRow; r < boxRow + 3; r++) {
                    for (int c = boxCol; c < boxCol + 3; c++) {
                        if (r != i || c != j) {
                            queue.add(new Arc(current, cells[r][c]));
                        }
                    }
                }
            }
        }
    }

    private static boolean revise(Cell[][] cells, Arc arc, List<String> steps, int iteration) {
        Cell xi = arc.getXi();
        Cell xj = arc.getXj();

        boolean revised = false;
        Set<Integer> toRemove = new HashSet<>();

        for (int valueI : xi.getDomain()) {
            boolean hasConsistentValue = false;

            for (int valueJ : xj.getDomain()) {
                if (valueI != valueJ) {
                    hasConsistentValue = true;
                    break;
                }
            }

            if (!hasConsistentValue) {
                toRemove.add(valueI);
                revised = true;
            }
        }

        if (revised) {
            for (int value : toRemove) {
                xi.removeFromDomain(value);
            }

            steps.add("Iteration " + iteration + ": Revised cell (" + xi.getRow() + "," + xi.getCol() +
                    ") - Removed " + toRemove + " - Domain now: " + xi.getDomain());
        }

        return revised;
    }

    private static void addNeighborArcs(Cell[][] cells, Cell xi, Queue<Arc> queue) {
        int i = xi.getRow();
        int j = xi.getCol();

        for (int k = 0; k < 9; k++) {
            if (k != j) queue.add(new Arc(cells[i][k], xi));
            if (k != i) queue.add(new Arc(cells[k][j], xi));
        }

        int boxRow = (i / 3) * 3;
        int boxCol = (j / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if (r != i || c != j) {
                    queue.add(new Arc(cells[r][c], xi));
                }
            }
        }
    }

    private static Board updateBoardFromDomains(Board board, Cell[][] cells, List<String> steps) {
        Board result = board.copy();
        steps.add("\n=== Updating Board from Singleton Domains ===");

        int updates = 0;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                if (cells[i][j].hasSingletonDomain()) {
                    int value = cells[i][j].getSingletonValue();
                    result.setCell(i, j, value);
                    if (board.getCell(i, j) == 0) {
                        steps.add("Cell (" + i + "," + j + ") = " + value);
                        updates++;
                    }
                }
            }
        }

        steps.add("Total cells filled by AC-3: " + updates);
        return result;
    }
}
