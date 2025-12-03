import React from 'react';
import './SudokoBoard.css';

function SudokuBoard({ grid, solution, originalGrid, domains, onCellChange, editable }) {
  
  const handleCellInput = (row, col, value) => {
    const num = parseInt(value) || 0;
    if (num >= 0 && num <= 9) {
      onCellChange(row, col, num);
    }
  };

  const isOriginalCell = (row, col) => {
    return originalGrid && originalGrid[row][col] !== 0;
  };

  const getCellClass = (row, col) => {
    let classes = ['cell'];
    
    if (isOriginalCell(row, col)) {
      classes.push('original');
    }
    
    if (solution && grid[row][col] !== 0 && grid[row][col] === solution[row][col]) {
      classes.push('solved');
    }
    
    if ((row + 1) % 3 === 0 && row < 8) classes.push('bottom-border');
    if ((col + 1) % 3 === 0 && col < 8) classes.push('right-border');
    
    return classes.join(' ');
  };

  const getDomainInfo = (row, col) => {
    if (domains && domains[row] && domains[row][col]) {
      return Array.from(domains[row][col].domain).sort().join(', ');
    }
    return '';
  };

  return (
    <div className="sudoku-board-container">
      <div className="sudoku-board">
        {grid.map((row, i) => (
          <div key={i} className="row">
            {row.map((cell, j) => (
              <div key={`${i}-${j}`} className="cell-wrapper">
                <input
                  type="text"
                  className={getCellClass(i, j)}
                  value={cell === 0 ? '' : cell}
                  onChange={(e) => handleCellInput(i, j, e.target.value)}
                  disabled={!editable || isOriginalCell(i, j)}
                  maxLength="1"
                  title={getDomainInfo(i, j) ? `Domain: {${getDomainInfo(i, j)}}` : ''}
                />
                {domains && cell === 0 && (
                  <div className="domain-hint">
                    {getDomainInfo(i, j)}
                  </div>
                )}
              </div>
            ))}
          </div>
        ))}
      </div>
    </div>
  );
}

export default SudokuBoard;