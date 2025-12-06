import React, { useState } from 'react';

const API_BASE = 'http://localhost:8080/api/sudoku';

export default function SudokuApp() {
  const [mode, setMode] = useState('input');
  const [grid, setGrid] = useState(Array(9).fill(null).map(() => Array(9).fill(0)));
  const [initialGrid, setInitialGrid] = useState(Array(9).fill(null).map(() => Array(9).fill(0)));
  const [message, setMessage] = useState({ type: '', text: '' });
  const [loading, setLoading] = useState(false);
  const [arcInfo, setArcInfo] = useState(null);

  const showMessage = (type, text, duration = 3000) => {
    setMessage({ type, text });
    if (duration) setTimeout(() => setMessage({ type: '', text: '' }), duration);
  };

  const resetBoard = () => {
    const empty = Array(9).fill(null).map(() => Array(9).fill(0));
    setGrid(empty);
    setInitialGrid(empty);
    setMessage({ type: '', text: '' });
    setArcInfo(null);
  };

  const generatePuzzle = async (emptyCells) => {
    setLoading(true);
    setMessage({ type: '', text: '' });
    try {
      const res = await fetch(`${API_BASE}/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ emptyCells })
      });
      const data = await res.json();
      
      if (data.success) {
        setGrid(data.board.grid);
        setInitialGrid(JSON.parse(JSON.stringify(data.board.grid)));
        showMessage('success', `Puzzle generated!`);
        setMode('generate');
      } else {
        showMessage('error', data.message);
      }
    } catch (err) {
      showMessage('error', 'Failed to connect to server');
    }
    setLoading(false);
  };

  const validateMove = async (row, col, value) => {
    if (value === 0) return true;
    
    const testGrid = grid.map(r => [...r]);
    testGrid[row][col] = value;
    
    try {
      const res = await fetch(`${API_BASE}/validate-move`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ board: { grid: testGrid }, row, col })
      });
      const data = await res.json();
      
      if (!data.valid) {
        showMessage('error', data.message, 2000);
        return false;
      }
      return true;
    } catch (err) {
      showMessage('error', 'Validation failed');
      return false;
    }
  };

  const handleCellChange = async (row, col, value) => {
    if (initialGrid[row][col] !== 0) return;
    
    const numValue = value === '' ? 0 : parseInt(value);
    if (isNaN(numValue) || numValue < 0 || numValue > 9) return;
    
    setMessage({ type: '', text: '' });
    
    const isValid = await validateMove(row, col, numValue);
    
    if (isValid || numValue === 0) {
      const newGrid = grid.map(r => [...r]);
      newGrid[row][col] = numValue;
      setGrid(newGrid);
      
      if (numValue !== 0) {
        showMessage('success', 'Valid move!', 1500);
      }
    }
  };

  const solveBacktrack = async () => {
    setLoading(true);
    setMessage({ type: '', text: '' });
    setArcInfo(null);
    
    try {
      const res = await fetch(`${API_BASE}/solve`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ grid })
      });
      const data = await res.json();
      
      if (data.success) {
        setGrid(data.board.grid);
        showMessage('success', 'Solved with Backtracking!');
      } else {
        showMessage('error', data.message);
      }
    } catch (err) {
      showMessage('error', 'Failed to solve');
    }
    setLoading(false);
  };

  const solveArcConsistency = async () => {
    setLoading(true);
    setMessage({ type: '', text: '' });
    setArcInfo(null);
    
    try {
      const res = await fetch(`${API_BASE}/solve-arc-consistency`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ grid })
      });
      const data = await res.json();
      
      if (data.solved) {
        setGrid(data.finalBoard.grid);
        showMessage('success', `Solved with Arc Consistency! (${data.totalIterations} iterations)`);
        setArcInfo(data);
      } else {
        showMessage('error', data.message, 5000);
        setArcInfo(data);
      }
    } catch (err) {
      showMessage('error', 'Failed to solve');
    }
    setLoading(false);
  };

  const isInitialCell = (row, col) => initialGrid[row][col] !== 0;

  return (
    <div style={{ minHeight: '100vh', background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', padding: '20px' }}>
      <div style={{ maxWidth: '1400px', margin: '0 auto' }}>
        
        {/* Header */}
        <div style={{ textAlign: 'center', marginBottom: '30px' }}>
          <h1 style={{ fontSize: '48px', fontWeight: 'bold', color: 'white', margin: '0 0 10px 0' }}>
            Sudoku Solver
          </h1>
          <p style={{ color: 'rgba(255,255,255,0.9)', fontSize: '16px' }}>
            CSP with Backtracking & Arc Consistency
          </p>
        </div>

        {/* Mode Selection */}
        <div style={{ background: 'white', borderRadius: '12px', padding: '24px', marginBottom: '20px', boxShadow: '0 4px 6px rgba(0,0,0,0.1)' }}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: '20px' }}>
            <button
              onClick={() => { setMode('input'); resetBoard(); }}
              style={{
                padding: '16px',
                borderRadius: '8px',
                border: 'none',
                fontWeight: '600',
                fontSize: '16px',
                cursor: 'pointer',
                background: mode === 'input' ? 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' : '#f3f4f6',
                color: mode === 'input' ? 'white' : '#374151',
                transition: 'all 0.3s'
              }}
            >
              ✏️ Manual Input
            </button>
            <button
              onClick={() => setMode('generate')}
              style={{
                padding: '16px',
                borderRadius: '8px',
                border: 'none',
                fontWeight: '600',
                fontSize: '16px',
                cursor: 'pointer',
                background: mode === 'generate' ? 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' : '#f3f4f6',
                color: mode === 'generate' ? 'white' : '#374151',
                transition: 'all 0.3s'
              }}
            >
              🎲 Generate Puzzle
            </button>
          </div>

          {mode === 'generate' && (
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '12px' }}>
              <button
                onClick={() => generatePuzzle(30)}
                disabled={loading}
                style={{
                  padding: '12px',
                  borderRadius: '8px',
                  border: 'none',
                  background: '#10b981',
                  color: 'white',
                  fontWeight: '600',
                  cursor: loading ? 'not-allowed' : 'pointer',
                  opacity: loading ? 0.5 : 1
                }}
              >
                😊 Easy (30)
              </button>
              <button
                onClick={() => generatePuzzle(40)}
                disabled={loading}
                style={{
                  padding: '12px',
                  borderRadius: '8px',
                  border: 'none',
                  background: '#f59e0b',
                  color: 'white',
                  fontWeight: '600',
                  cursor: loading ? 'not-allowed' : 'pointer',
                  opacity: loading ? 0.5 : 1
                }}
              >
                🤔 Medium (40)
              </button>
              <button
                onClick={() => generatePuzzle(50)}
                disabled={loading}
                style={{
                  padding: '12px',
                  borderRadius: '8px',
                  border: 'none',
                  background: '#ef4444',
                  color: 'white',
                  fontWeight: '600',
                  cursor: loading ? 'not-allowed' : 'pointer',
                  opacity: loading ? 0.5 : 1
                }}
              >
                😤 Hard (50)
              </button>
            </div>
          )}
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 400px', gap: '20px' }}>
          
          {/* Sudoku Grid */}
          <div style={{ background: 'white', borderRadius: '12px', padding: '24px', boxShadow: '0 4px 6px rgba(0,0,0,0.1)' }}>
            <div style={{ display: 'flex', justifyContent: 'center' }}>
              <div style={{ display: 'inline-block', border: '3px solid #1e1b4b', borderRadius: '4px' }}>
                {grid.map((row, i) => (
                  <div key={i} style={{ display: 'flex' }}>
                    {row.map((cell, j) => (
                      <input
                        key={`${i}-${j}`}
                        type="text"
                        maxLength="1"
                        value={cell === 0 ? '' : cell}
                        onChange={(e) => handleCellChange(i, j, e.target.value)}
                        disabled={isInitialCell(i, j)}
                        style={{
                          width: '50px',
                          height: '50px',
                          textAlign: 'center',
                          fontSize: '24px',
                          fontWeight: '600',
                          border: '1px solid #d1d5db',
                          borderRight: j % 3 === 2 && j !== 8 ? '3px solid #1e1b4b' : '1px solid #d1d5db',
                          borderBottom: i % 3 === 2 && i !== 8 ? '3px solid #1e1b4b' : '1px solid #d1d5db',
                          background: isInitialCell(i, j) ? '#e0e7ff' : 'white',
                          color: isInitialCell(i, j) ? '#3730a3' : '#6366f1',
                          cursor: isInitialCell(i, j) ? 'not-allowed' : 'text',
                          outline: 'none'
                        }}
                      />
                    ))}
                  </div>
                ))}
              </div>
            </div>

            {/* Message */}
            {message.text && (
              <div style={{
                marginTop: '20px',
                padding: '16px',
                borderRadius: '8px',
                background: message.type === 'error' ? '#fef2f2' : '#f0fdf4',
                border: `2px solid ${message.type === 'error' ? '#fca5a5' : '#86efac'}`,
                color: message.type === 'error' ? '#991b1b' : '#166534',
                fontWeight: '600',
                display: 'flex',
                alignItems: 'center',
                gap: '10px'
              }}>
                <span style={{ fontSize: '20px' }}>{message.type === 'error' ? '⚠️' : '✅'}</span>
                {message.text}
              </div>
            )}
          </div>

          {/* Controls */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
            
            {/* Solve Buttons */}
            <div style={{ background: 'white', borderRadius: '12px', padding: '20px', boxShadow: '0 4px 6px rgba(0,0,0,0.1)' }}>
              <h2 style={{ fontSize: '20px', fontWeight: 'bold', marginBottom: '16px', color: '#1f2937' }}>
                🎯 Solve Methods
              </h2>
              
              <button
                onClick={solveBacktrack}
                disabled={loading}
                style={{
                  width: '100%',
                  padding: '16px',
                  marginBottom: '12px',
                  borderRadius: '8px',
                  border: 'none',
                  background: 'linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%)',
                  color: 'white',
                  fontWeight: '600',
                  fontSize: '16px',
                  cursor: loading ? 'not-allowed' : 'pointer',
                  opacity: loading ? 0.5 : 1
                }}
              >
                ⚡ Backtracking (MRV + FC)
              </button>

              <button
                onClick={solveArcConsistency}
                disabled={loading}
                style={{
                  width: '100%',
                  padding: '16px',
                  marginBottom: '12px',
                  borderRadius: '8px',
                  border: 'none',
                  background: 'linear-gradient(135deg, #06b6d4 0%, #3b82f6 100%)',
                  color: 'white',
                  fontWeight: '600',
                  fontSize: '16px',
                  cursor: loading ? 'not-allowed' : 'pointer',
                  opacity: loading ? 0.5 : 1
                }}
              >
                ✨ Arc Consistency (AC-3)
              </button>

              <button
                onClick={resetBoard}
                style={{
                  width: '100%',
                  padding: '12px',
                  borderRadius: '8px',
                  border: 'none',
                  background: '#6b7280',
                  color: 'white',
                  fontWeight: '600',
                  fontSize: '14px',
                  cursor: 'pointer'
                }}
              >
                🔄 Reset Board
              </button>
            </div>

            {/* Arc Consistency Info */}
            {arcInfo && (
              <div style={{ background: 'white', borderRadius: '12px', padding: '20px', boxShadow: '0 4px 6px rgba(0,0,0,0.1)' }}>
                <h2 style={{ fontSize: '20px', fontWeight: 'bold', marginBottom: '16px', color: '#1f2937' }}>
                  📊 AC-3 Statistics
                </h2>
                
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px', marginBottom: '16px' }}>
                  <div style={{ background: '#ede9fe', borderRadius: '8px', padding: '16px', textAlign: 'center' }}>
                    <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#7c3aed' }}>
                      {arcInfo.totalIterations}
                    </div>
                    <div style={{ fontSize: '12px', color: '#6b7280', fontWeight: '600' }}>Iterations</div>
                  </div>
                  <div style={{ background: '#fce7f3', borderRadius: '8px', padding: '16px', textAlign: 'center' }}>
                    <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#db2777' }}>
                      {arcInfo.totalRevisions}
                    </div>
                    <div style={{ fontSize: '12px', color: '#6b7280', fontWeight: '600' }}>Revisions</div>
                  </div>
                  <div style={{ background: '#dbeafe', borderRadius: '8px', padding: '16px', textAlign: 'center' }}>
                    <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#0284c7' }}>
                      {arcInfo.executionTime || 0}ms
                    </div>
                    <div style={{ fontSize: '12px', color: '#6b7280', fontWeight: '600' }}>Time</div>
                  </div>
                </div>

                <div style={{
                  borderRadius: '8px',
                  padding: '12px',
                  textAlign: 'center',
                  fontWeight: 'bold',
                  fontSize: '14px',
                  background: arcInfo.solved ? '#d1fae5' : '#fef3c7',
                  color: arcInfo.solved ? '#065f46' : '#92400e',
                  marginBottom: '16px'
                }}>
                  {arcInfo.solved ? '✓ Fully Solved' : '⚠ Partially Solved'}
                </div>

                <details style={{ marginTop: '12px' }}>
                  <summary style={{ cursor: 'pointer', fontWeight: '600', color: '#4b5563', marginBottom: '8px' }}>
                    View Execution Steps
                  </summary>
                  <div style={{
                    background: '#f9fafb',
                    borderRadius: '8px',
                    padding: '12px',
                    maxHeight: '300px',
                    overflowY: 'auto',
                    fontSize: '12px',
                    fontFamily: 'monospace',
                    color: '#374151'
                  }}>
                    {arcInfo.steps.map((step, idx) => (
                      <div key={idx} style={{ padding: '4px 0' }}>{step}</div>
                    ))}
                  </div>
                </details>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}