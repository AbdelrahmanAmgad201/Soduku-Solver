import React from 'react';
import './Controls.css';

function Controls({ 
  mode, 
  loading, 
  isAnimating,
  onGenerate, 
  onSolve, 
  onValidate, 
  onShowAC,
  onClear,
  onReset
}) {
  return (
    <div className="controls">
      <div className="control-section">
        <h3>Generate Puzzle</h3>
        <div className="button-group">
          <button 
            onClick={() => onGenerate(1)} 
            disabled={loading || isAnimating}
            className="btn btn-easy"
          >
            Easy (36 clues)
          </button>
          <button 
            onClick={() => onGenerate(2)} 
            disabled={loading || isAnimating}
            className="btn btn-medium"
          >
            Medium (30 clues)
          </button>
          <button 
            onClick={() => onGenerate(3)} 
            disabled={loading || isAnimating}
            className="btn btn-hard"
          >
            Hard (25 clues)
          </button>
        </div>
      </div>

      <div className="control-section">
        <h3>Actions</h3>
        <div className="button-group">
          <button 
            onClick={onSolve} 
            disabled={loading || isAnimating}
            className="btn btn-solve"
          >
            {loading ? 'Solving...' : '🚀 Solve with AI'}
          </button>
          <button 
            onClick={onValidate} 
            disabled={loading || isAnimating}
            className="btn btn-validate"
          >
            ✓ Validate Board
          </button>
        </div>
      </div>

      <div className="control-section">
        <h3>Analysis</h3>
        <div className="button-group">
          <button 
            onClick={onShowAC} 
            disabled={loading || isAnimating}
            className="btn btn-ac"
          >
            🔍 Show Arc Consistency
          </button>
        </div>
      </div>

      <div className="control-section">
        <h3>Reset</h3>
        <div className="button-group">
          <button 
            onClick={onReset} 
            disabled={loading || isAnimating}
            className="btn btn-reset"
          >
            ↺ Reset to Original
          </button>
          <button 
            onClick={onClear} 
            disabled={loading || isAnimating}
            className="btn btn-clear"
          >
            ✕ Clear Board
          </button>
        </div>
      </div>
    </div>
  );
}

export default Controls;
