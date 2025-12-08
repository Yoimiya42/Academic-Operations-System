import React, { useState, useEffect } from "react";
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Alert,
  Stack
} from "@mui/material";
import request from "../api/request";
import { API } from "../api/endpoints";

export default function EditStudentDialog({ open, studentId, onClose, onUpdated }) {
  const [student, setStudent] = useState(null);
  const [error, setError] = useState("");

  // ---------------------
  // Load student details
  // ---------------------
  useEffect(() => {
    if (open && studentId) {
      request.get(`${API.ADMIN.SDR_STUDENTS}/${studentId}`)
        .then(res => setStudent(res.data))
        .catch(err => setError("Failed to load student"));
    }
  }, [open, studentId]);

  if (!student) return null;

  // ---------------------
  // Save update
  // ---------------------
  const handleSave = async () => {
    try {
      await request.put(`${API.ADMIN.SDR_STUDENTS}/${studentId}`, student);
      onUpdated();
      onClose();
    } catch (err) {
      setError("Update failed: " + (err.response?.data?.message || err.message));
    }
  };

  return (
    <Dialog open={open} onClose={onClose}>
      <DialogTitle>Edit Student</DialogTitle>
      <DialogContent>
        <Stack spacing={2} sx={{ mt: 1 }}>
          
          <TextField
            label="Username"
            value={student.userName}
            disabled
          />

          <TextField
            label="Email"
            value={student.email}
            onChange={(e) => setStudent({ ...student, email: e.target.value })}
          />

          <TextField
            label="First Name"
            value={student.firstName}
            onChange={(e) => setStudent({ ...student, firstName: e.target.value })}
          />

          <TextField
            label="Last Name"
            value={student.lastName}
            onChange={(e) => setStudent({ ...student, lastName: e.target.value })}
          />

          {error && <Alert color="error">{error}</Alert>}
        </Stack>
      </DialogContent>

      <DialogActions>
        <Button onClick={onClose}>Cancel</Button>
        <Button variant="contained" onClick={handleSave}>
          Save
        </Button>
      </DialogActions>
    </Dialog>
  );
}
