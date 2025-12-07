import React, { useState } from "react";
import request from "../api/request";
import { Paper, TextField, Button, Typography, Alert, Box, Stack } from "@mui/material";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function ModuleAvgLookup() {
  const [moduleCode, setModuleCode] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const clearState = () => {
    setResult(null);
    setError(null);
    setLoading(false);
  };

  const getModuleAvg = async () => {
    if (!moduleCode) {
      setError(`Please enter a valid Module Code.`);
      return;
    }
    clearState();
    setLoading(true);

    try {
      // backend API: /api/report/modules/{code}/average-grade
      const response = await request.get(`${API_ENDPOINT}${API.ADMIN.REPORT_MODULE_AVG(moduleCode)}`);
      setResult({ 
        code: moduleCode.toUpperCase(), 
        average: response.data.averageGrade.toFixed(2) 
      });
    } catch (e) {
      const errorData = e.response?.data;
      const backendMsg = errorData?.message || JSON.stringify(errorData) || e.message;
      setError(`Error getting Student average: ${backendMsg}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Paper sx={{ padding: "30px", marginTop: "30px" }}>
      <Typography variant="h5" gutterBottom>
        Module Average Grade Lookup
      </Typography>
      
      <Stack direction="row" spacing={3} sx={{ mb: 3 }} alignItems="center">
        <TextField
          label="Module Code"
          value={moduleCode}
          onChange={(e) => setModuleCode(e.target.value.toUpperCase())}
          onKeyDown={(e) => e.key === 'Enter' && getModuleAvg()}
        />
        <Button onClick={getModuleAvg} variant="contained" color="secondary" disabled={loading}>
          {loading && !result ? "Calculating..." : "Get Module Avg"}
        </Button>
      </Stack>

      {error && <Alert severity="error">{error}</Alert>}
      {result && (
        <Alert severity="success">
          <Typography variant="h6">
            Module {result.code} Average Grade: 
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

export default ModuleAvgLookup;