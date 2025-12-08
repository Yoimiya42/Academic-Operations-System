import React, { useEffect, useState } from "react";
import axios from "axios";
import request from "../api/request";
import {
  Container,
  Typography,
  Paper,
  Button,
  Alert,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Divider,
  TextField,
  Stack
} from "@mui/material";
import { useNavigate } from "react-router-dom";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function TeacherDashboard() {
  const [modules, setModules] = useState([]);
  const [selectedModule, setSelectedModule] = useState(null);
  const [moduleGrades, setModuleGrades] = useState([]);
  const [editDialogOpen, setEditDialogOpen] = useState(false);

  const [currentGradeId, setCurrentGradeId] = useState(null);
  const [currentScore, setCurrentScore] = useState("");

  const [error, setError] = useState("");
  const navigate = useNavigate();

  useEffect(() => {
    fetchModules();
  }, []);

  const getAuthConfig = () => ({
    headers: { Authorization: "Bearer " + localStorage.getItem("token") },
  });

  // ---------------------------------------
  // Fetch the teacher's modules
  // ---------------------------------------
  const fetchModules = async () => {
    try {
      const res = await request.get(
        `${API.TEACHER.MODULES}`,
        getAuthConfig()
      );

      const mods = res.data.data || [];
      setModules(mods);

      // Auto-select first module
      if (mods.length > 0) {
        selectModule(mods[0].code);
      }
    } catch (err) {
      console.error(err);
      setError("Failed to load modules");
    }
  };

  // ---------------------------------------
  // Select a module and load its grades
  // ---------------------------------------
  const selectModule = async (moduleCode) => {
    try {
      setSelectedModule(moduleCode);

      const res = await request.get(
        `${API.TEACHER.MODULES_GRADES(moduleCode)}`,
        getAuthConfig()
      );

      setModuleGrades(res.data.data || []);
    } catch (err) {
      console.error(err);
      setError("Failed to load grades");
    }
  };

  // ---------------------------------------
  // Open Update popup dialog
  // ---------------------------------------
  const openUpdateDialog = (gradeId, currentScore) => {
    setCurrentGradeId(gradeId);
    setCurrentScore(currentScore);
    setEditDialogOpen(true);
  };

  const closeDialog = () => {
    setEditDialogOpen(false);
    setCurrentGradeId(null);
    setCurrentScore("");
  };

  // ---------------------------------------
  // Update grade
  // ---------------------------------------
  const updateScore = async () => {
    // Validate currentScore before making API call
    const scoreNum = Number(currentScore);
    if (
      isNaN(scoreNum) ||
      !Number.isFinite(scoreNum) ||
      scoreNum < 0 ||
      scoreNum > 100
    ) {
      setError("Score must be a number between 0 and 100.");
      return;
    }
    try {
      await request.put(
        `${API.TEACHER.UPDATE_GRADE(selectedModule, currentGradeId)}`,
        {
            studentId: moduleGrades.find(g => g.gradeId === currentGradeId).studentId,
            moduleCode: selectedModule,
            score: scoreNum
        },
        getAuthConfig()
      );

      closeDialog();
      selectModule(selectedModule); // refresh grades
    } catch (err) {
      console.error(err);
      setError("Failed to update grade");
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    navigate("/login");
  };

  // --------------------------------------------------
  // UI
  // --------------------------------------------------
  return (
    <Container maxWidth="md" sx={{ mt: 4 }}>

      {/* Header */}
      <Stack direction="row" justifyContent="space-between" alignItems="center">
        <Typography variant="h4">Teacher Dashboard</Typography>
        <Button color="error" variant="outlined" onClick={handleLogout}>
          Logout
        </Button>
      </Stack>

      {error && (
        <Alert severity="error" sx={{ mt: 2 }}>
          {error}
        </Alert>
      )}

      {/* Show module title */}
      {selectedModule && (
        <Typography variant="h5" sx={{ mt: 4 }}>
          {selectedModule} –{" "}
          {modules.find((m) => m.code === selectedModule)?.name}
        </Typography>
      )}
      <Divider sx={{ mt: 3, mb: 2 }}>
        <Typography variant="subtitle1" color="text.secondary">
          Grades To Change (Only existing grades shown)
        </Typography>
      </Divider>
      {/* Grade list */}
      <Paper elevation={3} sx={{ mt: 2, p: 2 }}>
        {moduleGrades.map((g) => (
          <Stack
            key={g.gradeId}
            direction="row"
            justifyContent="space-between"
            alignItems="center"
            sx={{
              borderBottom: "1px solid #ddd",
              padding: "10px 0",
            }}
          >
            <Typography>
              {g.studentName} ({g.studentId})
            </Typography>

            <Typography sx={{ fontWeight: "bold" }}>{g.score}</Typography>

            <Button
              variant="contained"
              onClick={() => openUpdateDialog(g.gradeId, g.score)}
            >
              Update
            </Button>
          </Stack>
        ))}
      </Paper>

      {/* Update Score Dialog */}
      <Dialog open={editDialogOpen} onClose={closeDialog}>
        <DialogTitle>Update Student Grade</DialogTitle>
        <DialogContent>
          <TextField
            label="Score"
            type="number"
            fullWidth
            value={currentScore}
            onChange={(e) => setCurrentScore(e.target.value)}
            inputProps={{ min: 0, max: 100 }}
            sx={{ mt: 2 }}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={closeDialog}>Cancel</Button>
          <Button variant="contained" onClick={updateScore}>
            Save
          </Button>
        </DialogActions>
      </Dialog>

    </Container>
  );
}

export default TeacherDashboard;
