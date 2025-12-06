# Sudoku Solver - Project Report

## Table of Contents
1. [Project Overview](#project-overview)
2. [Data Structures](#data-structures)
3. [Algorithms](#algorithms)
4. [Assumptions](#assumptions)
5. [Sample Runs](#sample-runs)
6. [Performance Analysis](#performance-analysis)
7. [Extra Work & Enhancements](#extra-work--enhancements)

---

## Project Overview

This project implements a Sudoku puzzle solver using constraint satisfaction techniques. The solver combines two main approaches:
- **Arc Consistency 3 (AC-3)**: A constraint propagation algorithm that reduces the domain of variables
- **Backtracking**: Used as a fallback when AC-3 alone cannot solve the puzzle

The application consists of:
- **Backend**: Spring Boot REST API with solving algorithms
- **Frontend**: React-based UI for puzzle input, generation, and visualization

---

## Data Structures

### 1. **Board**
```java
public class Board {
    public int[][] grid = new int[9][9];          // Main 9x9 Sudoku grid
    boolean[][][] domains = new boolean[9][9][9]; // Domain tracking per cell
}
```
- **Purpose**: Represents the Sudoku puzzle state
- **Grid**: 0 represents empty cells, 1-9 represent assigned values
- **Domains**: Boolean array tracking possible values for each cell (3D: row × col × value)

### 2. **Arc (Constraint)**
```java
public static class Arc {
    private final Cell xi;  // Source cell
    private final Cell xj;  // Destination cell
}
```
- **Purpose**: Represents a directed constraint between two cells
- **Usage**: AC-3 algorithm processes arcs to enforce consistency

### 3. **Cell**
```java
public static class Cell {
    private final int row;
    private final int col;
}
```
- **Purpose**: Identifies a position on the Sudoku grid

### 4. **ArcConsistencyResult**
```java
public static class ArcConsistencyResult {
    private Board finalBoard;                    // Resulting board state
    private List<String> steps;                  // Step-by-step descriptions
    private List<DomainSnapshot> domainSnapshots; // Domain history
    private int totalRevisions;                  // AC-3 revision count
    private int totalIterations;                 // Iteration count
    private boolean solved;                      // Whether puzzle is solved
    private String message;                      // Status message
}
```
- **Purpose**: Encapsulates all information about the solving process
- **Snapshots**: Tracks domain changes for visualization

### 5. **DomainSnapshot**
```java
public static class DomainSnapshot {
    private int iteration;
    private String description;
    private Map<String, Set<Integer>> domains; // Maps cell coordinates to possible values
}
```
- **Purpose**: Records domain state at specific iteration points

---

## Algorithms

### 1. **Arc Consistency 3 (AC-3) Algorithm**

**Overview**: 
AC-3 is a constraint propagation algorithm that enforces arc consistency on a constraint satisfaction problem.

**Algorithm Steps**:
1. Initialize a queue with all arcs (Xi, Xj) where Xi and Xj are constrained
2. While queue is not empty:
   - Remove arc (Xi, Xj) from queue
   - If `REVISE(Xi, Xj)` removes values from Xi's domain:
     - If Xi's domain becomes empty: return failure (inconsistent)
     - Add all arcs (Xk, Xi) where Xk ≠ Xj and Xk is a neighbor of Xi to queue
3. Return success

**REVISE Function**:
- For each value v in Xi's domain:
  - If no value w in Xj's domain is consistent with v:
    - Remove v from Xi's domain
    - Return true if revision made

**Complexity**: O(e × d³) where e is number of arcs, d is domain size

**Implementation Details**:
- Tracks Sudoku constraints: row, column, and 3×3 box conflicts
- Records all revisions and iterations for analysis
- Identifies cells that can be determined uniquely

### 2. **Backtracking Algorithm**

**Overview**:
When AC-3 alone cannot solve the puzzle, backtracking searches the solution space.

**Algorithm Steps**:
1. Find empty cell (value = 0)
2. If no empty cell found: puzzle is solved
3. Try values 1-9 in the cell:
   - Check if value is valid (no conflicts)
   - Recursively solve remaining cells
   - If successful: return true
   - If fails: undo move and try next value
4. If all values fail: backtrack to previous cell

**Validation**:
- Row constraint: No duplicate in row
- Column constraint: No duplicate in column
- Box constraint: No duplicate in 3×3 box

**Optimization**: Integrates with AC-3 results to reduce search space

### 3. **Puzzle Generation**

**Algorithm**:
1. Start with empty 9×9 grid
2. Fill cells randomly while maintaining validity
3. Use backtracking with constraints
4. Once solvable puzzle found, remove clues to reach desired difficulty

**Difficulty Levels**:
- **Easy**: 30-40 clues (40-49 empty cells)
- **Intermediate**: 20-30 clues (50-60 empty cells)
- **Hard**: 10-20 clues (60+ empty cells)

---

## Assumptions

1. **Valid Input Puzzles**: Input boards are assumed to have at most one solution
2. **Standard Sudoku Rules**: Only classic 9×9 Sudoku with no variants
3. **Single Solution**: Generated puzzles are designed to have exactly one solution
4. **Constraint Completeness**: All standard Sudoku constraints are implemented (rows, columns, boxes)
5. **Initial Configuration**: At least some clues must be provided (not completely empty)

---

## Sample Runs

### Sample Run 1: Easy Puzzle with Arc Consistency


**Initial Board State**:

![Easy Arc](samples/easy_arc.png)

**Solved Board - Tree - Performance**:

![Easy Arc Solved](samples/easy_arc_solved.png)



---

### Sample Run 2: Intermediate Puzzle with Arc Consistency

**Initial Board State**:

![Med Arc](samples/med_arc.png)


**Solved Board - Tree - Performance**:

![Med Arc Solved](samples/med_arc_solved.png)


---

### Sample Run 3: Hard Puzzle with Arc Consistency
**Initial Board State**:

![Hard Arc](samples/hard_arc.png)


**Solved Board - Tree - Performance**:

![Hard Arc Solved](samples/hard_arc_solved.png)

---

## Performance Analysis

### Comparison: Easy vs Intermediate vs Hard Puzzles

**Performance Metrics Table**:

| Metric | Easy | Intermediate | Hard |
|--------|------|--------------|------|
| **Total Time (ms)** | 9ms | 7ms | 13ms |
| **AC-3 Iterations** | 4 | 6 | 17 |
| **AC-3 Revisions** | 25 | 51 | 159 |


---

## Extra Work & Enhancements

### 1. **Frontend Enhancements**
- Real-time move validation during puzzle solving
- Visual feedback for valid/invalid moves
- Arc consistency step-by-step visualization

### 2. **Puzzle Generation**
- Multiple difficulty levels (Easy, Intermediate, Hard)
- Ensures generated puzzles have unique solutions
- Random puzzle generation for variety

### 3. **Constraint Satisfaction Details**
- Comprehensive arc consistency tracking
- Step-by-step logging of algorithm decisions

---


## How to Run

### Backend:
```bash
cd back
./mvnw spring-boot:run
```

### Frontend:
```bash
cd frontend
npm install
npm run dev
```

**Access Application**: `http://localhost:5173`

---
