import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/sudoku';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const solvePuzzle = async (grid) => {
  try {
    const response = await api.post('/solve', { grid });
    return response.data;
  } catch (error) {
    throw new Error(error.response?.data?.message || 'Failed to solve puzzle');
  }
};

export const generatePuzzle = async (difficulty) => {
  try {
    const response = await api.post('/generate', { difficulty });
    return response.data;
  } catch (error) {
    throw new Error(error.response?.data?.message || 'Failed to generate puzzle');
  }
};

export const validateBoard = async (grid) => {
  try {
    const response = await api.post('/validate', { grid });
    return response.data;
  } catch (error) {
    throw new Error(error.response?.data?.message || 'Failed to validate board');
  }
};

export const getArcConsistency = async (grid) => {
  try {
    const response = await api.post('/arc-consistency', { grid });
    return response.data;
  } catch (error) {
    throw new Error(error.response?.data?.message || 'Failed to get arc consistency');
  }
};