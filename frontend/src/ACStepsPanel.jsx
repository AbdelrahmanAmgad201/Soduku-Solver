import React, { useRef, useEffect } from 'react';
import './ACStepsPanel.css';

function ACStepsPanel({ steps, currentStep, onStepChange }) {
  const stepsEndRef = useRef(null);

  useEffect(() => {
    stepsEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [steps]);

  if (!steps || steps.length === 0) {
    return (
      <div className="ac-steps-panel">
        <h2>Arc Consistency Steps</h2>
        <div className="no-steps">
          <p>No steps to display yet.</p>
          <p>Generate a puzzle and click "Show Arc Consistency" to see the AC-3 algorithm in action.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="ac-steps-panel">
      <h2>Arc Consistency (AC-3) Steps</h2>
      <div className="steps-info">
        <p>Total Steps: {steps.length}</p>
      </div>
      
      <div className="steps-container">
        {steps.map((step, index) => (
          <div 
            key={index} 
            className={`step ${index === currentStep ? 'active' : ''} ${
              step.includes('===') ? 'header' : 
              step.includes('INCONSISTENCY') ? 'error' :
              step.includes('Complete') ? 'success' : ''
            }`}
          >
            <span className="step-number">{index + 1}</span>
            <span className="step-text">{step}</span>
          </div>
        ))}
        <div ref={stepsEndRef} />
      </div>
    </div>
  );
}

export default ACStepsPanel;