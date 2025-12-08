import React from "react";
import axios from "axios";
import request from "../api/request";
import {
  Paper,
  TextField,
  Button,
  Typography,
  Alert,
  Stack,
} from "@mui/material";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function AddStudent(props) {
  const emptyStudent = {
    id: "",
    userName: "",
    email: "",
    firstName: "",
    lastName: "",
  };

  const [student, setStudent] = React.useState(emptyStudent);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState();

  const isUpdate = Boolean(student.id);

  function handleChange(e) {
    const { name, value } = e.target;
    // id must be number
    const val = name === "id" ? (value ? Number(value) : "") : value;
    setStudent({ ...student, [name]: val });
  }

  function addRequest() {
    // clear status
    setError(null);
    setSuccess(null);

    if (props.onError) props.onError(null);
    if (props.onSuccess) props.onSuccess(null);

    request
      .post(`${API.ADMIN.SDR_STUDENTS}`, student)
      .then(() => {
        const successMsg = `Student ${student.userName} added successfully!`;
        setSuccess(successMsg);
        if (props.onSuccess) props.onSuccess(successMsg);

        props.update();
        setStudent(emptyStudent);
      })
      .catch((error) => {
        const errorData = error.response?.data;
        const backendMsg = errorData?.message || JSON.stringify(errorData) || "(Check if student ID exists)";

        const errorMsg = `UPDATE Error: ${backendMsg}`;
        setError(errorMsg);
        if (props.onError) props.onError(errorMsg);
      });
  }

function updateRequest() {
  setError(null);
  setSuccess(null);

  if (!student.id) {
    setError("Student ID is required for update.");
    return;
  }

  const updatePayload = {
    email: student.email,
    firstName: student.firstName,
    lastName: student.lastName
  };

  request.put(`${API.ADMIN.SDR_STUDENTS}/${student.id}`, updatePayload)
    .then(() => {
      const msg = `Student ${student.id} updated successfully!`;
      setSuccess(msg);
      props.onSuccess?.(msg);
      props.update();
      setStudent(emptyStudent);
    })
    .catch((error) => {
      const backendMsg =
        error.response?.data?.message || JSON.stringify(error.response?.data);
      const msg = `UPDATE Error: ${backendMsg}`;
      setError(msg);
      props.onError?.(msg);
    });
}


  return (
    <Paper sx={{ padding: "30px" }}>
      <Typography variant="h5">Manage Student</Typography>
      <br />
      <TextField
        label="Username"
        name="userName"
        value={student.userName}
        onChange={handleChange}
        disabled={isUpdate}  
        helperText={isUpdate 
          ? "Username cannot be changed after creation." 
          : "Once created, it cannot be modified. We will generate a student account with the same username for them to log in."}
      />
      <TextField
        label="Student ID"
        name="id"
        value={student.id}
        onChange={handleChange}
        helperText="Required for Add and Update."
        type="number" 
      />
      <TextField
        label="email"
        name="email"
        value={student.email}
        onChange={handleChange}
      />
      <br />
      <br />
      <TextField
        label="First Name"
        name="firstName"
        value={student.firstName}
        onChange={handleChange}
      />
      <TextField
        label="Last Name"
        name="lastName"
        value={student.lastName}
        onChange={handleChange}
      />
      <br />
      <br />
      <Stack direction="row" spacing={2}>
        <Button onClick={addRequest} variant="contained" color="primary">
          Add New Student
        </Button>
        <Button onClick={updateRequest} variant="contained" color="secondary">
          Update Existing Student
        </Button>
      </Stack>
      <br />
      <br />
      {error && <Alert color="error">{error}</Alert>}
      {success && <Alert color="success">{success}</Alert>}
    </Paper>
  );
}

export default AddStudent;