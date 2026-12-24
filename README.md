# Sudoku solver

Solves Sudoku in your browser and shows how it got there. You can type in a puzzle, or let it make an easy, medium or hard one.

![A solved puzzle](samples/med_arc_solved.png)

It has two ways to solve:

- **Arc consistency** crosses out numbers that can't fit until only one is left in each square. If it gets stuck, it starts trying numbers.
- **Backtracking** tries numbers and goes back when one doesn't work, starting with the squares that have the fewest options.

Our three sample puzzles took 7 to 13 milliseconds with arc consistency.

The solver is Java with Spring Boot, and the page is React. [REPORT.md](REPORT.md) explains the design.

## Run it

You need Java and Node.js. Start both parts, each in its own terminal:

```bash
cd back
./mvnw spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

Then open http://localhost:5173.

## Made by

Abdelrahman Amgad and Badr Elsayed, for an AI course at Alexandria University.
