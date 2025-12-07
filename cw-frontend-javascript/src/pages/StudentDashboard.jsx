import React, { useEffect, useState } from "react";
import request from "../api/request";
import { Container, Typography, Table, TableBody, TableCell, TableHead, TableRow, Paper, Button, Alert } from "@mui/material";
import { useNavigate } from "react-router-dom";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function StudentDashboard() {
  const [grades, setGrades] = useState([]);
  const [average, setAverage] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    fetchMyData();
  }, []);

  const fetchMyData = async () => {
    try {
      const token = localStorage.getItem("token"); // get Token
      const config = {
        headers: { Authorization: `Bearer ${token}` }
      };

      // get Grades list and compute avg grade
      const [gradesRes, avgRes] = await Promise.all([
        request.get(`${API_ENDPOINT}${API.STUDENT.GRADES}`, config), 
        request.get(`${API_ENDPOINT}${API.STUDENT.AVERAGE_GRADE}`, config)
      ]);
      
      console.log("DEBUG Grades Data:", gradesRes.data);
      console.log("Type of Data:", typeof gradesRes.data);
      console.log("Is Array?", Array.isArray(gradesRes.data));

      setGrades(gradesRes.data);
      setAverage(avgRes.data.averageGrade);
    } catch (error) {
      console.error("Failed to fetch student data", error);
      if (error.response && error.response.status === 401) {
          alert("Session expired, please login again.");
          navigate("/login");
      }
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    navigate("/login");
  };

  return (
    <Container maxWidth="md" sx={{ mt: 4 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <Typography variant="h4">My Student Portal</Typography>
        <Button variant="outlined" color="error" onClick={handleLogout}>Logout</Button>
      </div>

      {/* Avg Grade */}
      {average !== null && average != undefined && (
        <Alert severity="info" sx={{ mb: 3 }}>
          Your Overall Average Grade is: <strong>{average.toFixed(2)}</strong>
        </Alert>
      )}

      {/* Grades List */}
      <Paper elevation={3}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Module Code</TableCell>
              <TableCell>Module Name</TableCell>
              <TableCell>Score</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {grades.map((grade) => (
              <TableRow key={grade.gradeId}>
                <TableCell>{grade.moduleCode}</TableCell>
                <TableCell>{grade.moduleName}</TableCell>
                <TableCell>{grade.score}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Paper>
    </Container>
  );
}

export default StudentDashboard;