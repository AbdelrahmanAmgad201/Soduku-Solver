import React, { useState } from 'react';
import './App.css';
import SudokuBoard from './SudokoBoard';
import Controls from './Controls';
import ACStepsPanel from './ACStepsPanel';
import { solvePuzzle, generatePuzzle, validateBoard, getArcConsistency } from './api';

function App() {
  const [mode, setMode] = useState(1); // 1: AI Solves, 2: User Input
  const [grid, setGrid] = useState(Array(9).fill().map(() => Array(9).fill(0)));
  const [solution, setSolution] = useState(null);
  const [originalGrid, setOriginalGrid] = useState(null);
  const [acSteps, setAcSteps] = useState([]);
  const [domains, setDomains] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [isAnimating, setIsAnimating] = useState(false);
  const [currentStep, setCurrentStep] = useState(0);

  const handleGenerate = async (difficulty) => {
    setLoading(true);
    setMessage('Generating puzzle...');
    try {
      const result = await generatePuzzle(difficulty);
      setGrid(result.grid);
      setOriginalGrid(JSON.parse(JSON.stringify(result.grid)));
      setSolution(null);
      setAcSteps([]);
      setDomains(null);
      setCurrentStep(0);
      setMessage('Puzzle generated! Click "Solve with AI" to see the solution.');
    } catch (error) {
      setMessage('Error generating puzzle: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSolve = async () => {
    setLoading(true);
    setMessage('Solving puzzle...');
    setCurrentStep(0);
    
    try {
      const result = await solvePuzzle(grid);
      
      if (result.solvable) {
        setSolution(result.solution);
        setAcSteps(result.arcConsistencySteps || []);
        setDomains(result.domains);
        setMessage('Puzzle solved successfully!');
        
        // Start animation
        if (mode === 1) {
          animateSolution(result.solution);
        }
      } else {
        setMessage('Puzzle is unsolvable: ' + result.message);
      }
    } catch (error) {
      setMessage('Error solving puzzle: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const animateSolution = (solutionGrid) => {
    setIsAnimating(true);
    const emptyCells = [];
    
    for (let i = 0; i < 9; i++) {
      for (let j = 0; j < 9; j++) {
        if (grid[i][j] === 0) {
          emptyCells.push({ row: i, col: j, value: solutionGrid[i][j] });
        }
      }
    }

    let index = 0;
    const interval = setInterval(() => {
      if (index < emptyCells.length) {
        const { row, col, value } = emptyCells[index];
        setGrid(prevGrid => {
          const newGrid = prevGrid.map(r => [...r]);
          newGrid[row][col] = value;
          return newGrid;
        });
        index++;
      } else {
        clearInterval(interval);
        setIsAnimating(false);
      }
    }, 50);
  };

  const handleValidate = async () => {
    setLoading(true);
    setMessage('Validating board...');
    
    try {
      const result = await validateBoard(grid);
      
      if (result.valid) {
        setMessage('✓ Board is valid! No constraint violations detected.');
      } else {
        setMessage('✗ Invalid board: ' + result.message);
      }
    } catch (error) {
      setMessage('Error validating: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleShowAC = async () => {
    setLoading(true);
    setMessage('Applying Arc Consistency...');
    
    try {
      const result = await getArcConsistency(grid);
      setAcSteps(result.steps || []);
      setDomains(result.domains);
      setMessage(`Arc Consistency complete! ${result.consistent ? 'Consistent' : 'Inconsistent'}`);
    } catch (error) {
      setMessage('Error: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCellChange = (row, col, value) => {
    if (mode === 2 && !isAnimating) {
      const newGrid = grid.map(r => [...r]);
      newGrid[row][col] = value;
      setGrid(newGrid);
    }
  };

  const handleClear = () => {
    setGrid(Array(9).fill().map(() => Array(9).fill(0)));
    setSolution(null);
    setOriginalGrid(null);
    setAcSteps([]);
    setDomains(null);
    setCurrentStep(0);
    setMessage('Board cleared.');
  };

  const handleReset = () => {
    if (originalGrid) {
      setGrid(JSON.parse(JSON.stringify(originalGrid)));
      setSolution(null);
      setAcSteps([]);
      setDomains(null);
      setCurrentStep(0);
      setMessage('Board reset to original puzzle.');
    }
  };

  return (
    <div className="App">
      <header className="app-header">
        <h1>🧩 Sudoku Solver with Arc Consistency (AC-3)</h1>
        <p>AI-Powered Sudoku Solver using Constraint Satisfaction Problem (CSP)</p>
      </header>

      <div className="mode-selector">
        <button 
          className={mode === 1 ? 'active' : ''} 
          onClick={() => setMode(1)}
        >
          Mode 1: AI Solves Generated Puzzle
        </button>
        <button 
          className={mode === 2 ? 'active' : ''} 
          onClick={() => setMode(2)}
        >
          Mode 2: Input Your Own Puzzle
        </button>
      </div>

      <div className="main-content">
        <div className="left-panel">
          <SudokuBoard 
            grid={grid}
            solution={solution}
            originalGrid={originalGrid}
            domains={domains}
            onCellChange={handleCellChange}
            editable={mode === 2 && !isAnimating}
          />

          <Controls
            mode={mode}
            loading={loading}
            isAnimating={isAnimating}
            onGenerate={handleGenerate}
            onSolve={handleSolve}
            onValidate={handleValidate}
            onShowAC={handleShowAC}
            onClear={handleClear}
            onReset={handleReset}
          />

          {message && (
            <div className={`message ${message.includes('✗') || message.includes('Error') ? 'error' : 'success'}`}>
              {message}
            </div>
          )}
        </div>

        <div className="right-panel">
          <ACStepsPanel 
            steps={acSteps} 
            currentStep={currentStep}
            onStepChange={setCurrentStep}
          />
        </div>
      </div>

      <footer className="app-footer">
        <p>Algorithms: Arc Consistency (AC-3) + Backtracking</p>
      </footer>
    </div>
  );
}

export default App;