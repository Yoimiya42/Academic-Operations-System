import React, { useState } from "react";
import axios from "axios";
import { Paper, TextField, Button, Typography, Alert, Box, Stack } from "@mui/material";
import { API_ENDPOINT } from "../config";

function StudentAvgLookup() {
  const [studentId, setStudentId] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const clearState = () => {
    setResult(null);
    setError(null);
    setLoading(false);
  };

  const getStudentAvg = async () => {
    if (!studentId) {
      setError("Please enter a valid Student ID.");
      return;
    }
    clearState();
    setLoading(true);

    try {
      // backend API: /api/report/students/{id}/average-grade
      const response = await axios.get(`${API_ENDPOINT}/api/report/students/${studentId}/average-grade`);
      setResult({ 
        id: studentId, 
        average: response.data.averageGrade.toFixed(2) 
      });
    } catch (e) {
      const message = e.response?.data || e.message;
      setError(`Error getting Student average: ${message}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Paper sx={{ padding: "30px", marginTop: "30px" }}>
      <Typography variant="h5" gutterBottom>
        Student Average Grade Lookup
      </Typography>
      
      <Stack direction="row" spacing={3} sx={{ mb: 3 }} alignItems="center">
        <TextField
          label="Student ID"
          value={studentId}
          onChange={(e) => setStudentId(e.target.value)}
          type="number"
          onKeyDown={(e) => e.key === 'Enter' && getStudentAvg()}
        />
        <Button onClick={getStudentAvg} variant="contained" disabled={loading}>
          {loading && !result ? "Calculating..." : "Get Student Avg"}
        </Button>
      </Stack>

      {error && <Alert severity="error">{error}</Alert>}
      {result && (
        <Alert severity="success">
          <Typography variant="h6">
            Student {result.id} Average Grade: 
            <strong> {result.average}</strong>
          </Typography>
        </Alert>
      )}
      {!result && !error && loading && (
          <Alert severity="info">Calculating average...</Alert>
      )}
    </Paper>
  );
}

export default StudentAvgLookup;