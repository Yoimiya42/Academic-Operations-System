import React, { useState } from "react";
import axios from "axios";
import request from "../api/request";
import { Paper, TextField, Button, Typography, Alert, Box, Stack, CircularProgress} from "@mui/material";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";
import EmailIcon from "@mui/icons-material/Email";

function StudentAvgLookup() {
  const [studentId, setStudentId] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const[emailLoading, setEmailLoading] = useState(false);
  const[emailSuccess, setEmailSuccess] = useState(null);

  const clearState = () => {
    setResult(null);
    setError(null);
    setLoading(false);
    setEmailSuccess(null);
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
      const response = await request.get(`${API.ADMIN.REPORT_STUDENT_AVG(studentId)}`);
      setResult({ 
        id: studentId, 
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

  const sendEmail = async() => {
    setEmailLoading(true);
    setEmailSuccess(null);
    setError(null);

    try {
      await request.post(`${API.ADMIN.REPORT_STUDENT_EMAIL(studentId)}`);
      setEmailSuccess(`Email Successfully send to Student ${studentId}`);
    } catch(e) {
      const errorData = e.response?.data;
      const backendMsg = errorData?.message || JSON.stringify(errorData) || e.message;
      setError(`Error getting Student average: ${backendMsg}`);
    } finally {
      setEmailLoading(false);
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
      {emailSuccess && <Alert severity="success" sx={{ mb: 2 }}>{emailSuccess}</Alert>}

{result && (
        <Alert severity="success" icon={false} sx={{ display: 'flex', alignItems: 'center' }}>
          <Stack direction="row" spacing={4} alignItems="center" justifyContent="space-between" sx={{ width: '100%' }}>

            <Typography variant="h6">
              Student {result.id} Average Grade: 
              <strong> {result.average}</strong>
            </Typography>

            <Button 
              variant="outlined" 
              color="success" 
              startIcon={emailLoading ? <CircularProgress size={20} /> : <EmailIcon />}
              onClick={sendEmail}
              disabled={emailLoading}
            >
              {emailLoading ? "Sending..." : "Email to Student"}
            </Button>

          </Stack>
        </Alert>
      )}

      {!result && !error && loading && (
          <Alert severity="info">Calculating average...</Alert>
      )}
    </Paper>
  );
}

export default StudentAvgLookup;