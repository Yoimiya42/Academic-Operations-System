import React from "react";
import axios from "axios";
import request from "../api/request";
import {
  Paper,
  TextField,
  Button,
  Typography,
  Alert,
  Box,
  Grid,
  Collapse,
} from "@mui/material";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function GetStudentById() {
  const [id, setId] = React.useState("");
  const [student, setStudent] = React.useState(null);
  const [error, setError] = React.useState();

  function findStudent() {
    if (!id) {
      setError("Please enter a Student ID to search.");
      setStudent(null);
      return;
    }
    setError(null);
    setStudent(null);

    request
      .get(`${API.ADMIN.SDR_STUDENTS}/${id}`)
      .then((response) => {
        setStudent(response.data);
      })
      .catch((error) => { 
        const errorData = error.response?.data;
        const backendMsg = errorData?.message || JSON.stringify(errorData) || error.message;
        if (error.response && error.response.status === 404) {
             setError(`Not Found: ${backendMsg}`);
        } else {
             setError(`Error: ${backendMsg}`);
        }
      });
  }

  return (
    <Paper sx={{ padding: "30px", marginTop: "30px" }}>
      <Typography variant="h5">Find Student by ID</Typography>
      <br />
      <Box sx={{ display: "flex", gap: 2, alignItems: "center" }}>
        <TextField
          label="Enter Student ID"
          value={id}
          onChange={(e) => setId(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && findStudent()} // could search by Enter
        />
        <Button onClick={findStudent} variant="contained">
          Find
        </Button>
      </Box>
      <br />

      {/* Error */}
      <Collapse in={!!error}>
        <Alert severity="error" onClose={() => setError(null)} sx={{ mb: 2 }}>
          {error}
        </Alert>
      </Collapse>

      {/* If student is found, show student */}
      {student && (
        <Box sx={{ marginTop: 2 }}>
          <Typography variant="h6">Student Found:</Typography>
          <Grid
            container
            style={{
              padding: "10px 0",
              fontWeight: "bold",
              borderBottom: "1px solid #ccc",
            }}
          >
            <Grid item xs={2}>ID</Grid>
            <Grid item xs={2}>First Name</Grid>
            <Grid item xs={2}>Last Name</Grid>
            <Grid item xs={2}>Username</Grid>
            <Grid item xs={3}>email</Grid>
            {/*<Grid item xs={1}>Actions</Grid>*/}
          </Grid>
          <Grid
            container
            style={{
              padding: "10px 0",
              backgroundColor: "#f9f9f9",
              alignItems: "center",
            }}
          >
            <Grid item xs={2}>{student.id}</Grid>
            <Grid item xs={2}>{student.firstName}</Grid>
            <Grid item xs={2}>{student.lastName}</Grid>
            <Grid item xs={2}>{student.userName}</Grid>
            <Grid item xs={3}>{student.email}</Grid>
            {/*<Grid item xs={1}>-</Grid>*/}
          </Grid>
        </Box>
      )}
    </Paper>
  );
}

export default GetStudentById;