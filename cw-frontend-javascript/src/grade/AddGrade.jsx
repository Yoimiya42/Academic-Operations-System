import React from "react";
import request from "../api/request";
import {
  Alert,
  Button,
  MenuItem,
  Paper,
  Select,
  Stack,
  TextField,
  Typography,
} from "@mui/material";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function AddGrade(props) {
  const emptyGrade = {
    studentId: "",
    moduleCode: "",
    score: "",
  };

  const [grade, setGrade] = React.useState(emptyGrade);
  const [students, setStudents] = React.useState([]);
  const [modules, setModules] = React.useState([]);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState();

  React.useEffect(() => {
    request
      .get(`${API_ENDPOINT}${API.ADMIN.SDR_STUDENTS}`)
      .then((response) => {
        setStudents(response.data._embedded.students);
      })
      .catch((response) => setError(response.message));

    request
      .get(`${API_ENDPOINT}${API.ADMIN.SDR_MODULES}`)
      .then((response) => setModules(response.data._embedded.modules))
      .catch((response) => setError(response.message));
  }, []);

  React.useEffect(() => {
    if (props.initialGrade) {
      setGrade({
        gradeId: props.initialGrade.gradeId ?? null,
        studentId: props.initialGrade.studentId ?? "",
        moduleCode: props.initialGrade.moduleCode ?? "",
        score: props.initialGrade.score ?? "",
      });
    }
  }, [props.initialGrade]);

  function handleChange(event) {
    const { name, value } = event.target;
    if (name === "score") {
      if (value < 0 || value > 100) return; 
    }
    setGrade({ ...grade, [name]: value });
  }

  function addRequest() {
    clearStatus();

    if (grade.score !== "" && 
      (grade.score.toString().includes('.') 
          || !Number.isInteger(Number(grade.score)))) {
      setError("Add Error: Score must be a whole number.");
      return;
    } 

    request
      .post(`${API_ENDPOINT}${API.ADMIN.GRADES}`, {
        studentId: grade.studentId ? Number(grade.studentId) : null,
        moduleCode: grade.moduleCode,
        score: grade.score ? Number(grade.score) : null,
      })
      .then(() => {
        const successMsg = "Grade added successfully.";
        handleSuccess(successMsg);
      })
      .catch((response) => handleError(response, "ADD"));
  }

  function updateRequest() {
    clearStatus();

    if (!grade.gradeId) {
      handleError({ message: "Grade ID is required for update." });
      return;
    }

    if (grade.score !== "" && (grade.score.toString().includes('.') || !Number.isInteger(Number(grade.score)))) {
      setError("Update Error: Score must be a whole number.");
      return;
    } 

    request
      .put(`${API_ENDPOINT}${API.ADMIN.GRADE(grade.gradeId)}`, {
        studentId: grade.studentId ? Number(grade.studentId) : null,
        moduleCode: grade.moduleCode,
        score: grade.score ? Number(grade.score) : null,
      })
      .then(() => {
        const successMsg = `Grade ${grade.gradeId} updated successfully.`;
        handleSuccess(successMsg);
      })
      .catch((response) => handleError(response, "UPDATE"));
  }

  function handleSuccess(message) {
    setSuccess(message);
    if (props.onSuccess) props.onSuccess(message);

    props.update();
    setGrade(emptyGrade);
    if (props.onClearInitial) props.onClearInitial();
  }

  function handleError(response, actionLabel) {
    const prefix = actionLabel ? `${actionLabel} Error: ` : "";
    let errorMsg = `${prefix}Unexpected error`;

    // Check if there is structured error information returned from the backend
    if (response.response && response.response.data) {
      const backendError = response.response.data;
      if (backendError.code && backendError.message) {
        // Format the code and message returned from the backend
        errorMsg = `${prefix}Code ${backendError.code}: ${backendError.message}`;
      } else if (response.message) {
        errorMsg = `${prefix}${response.message}`;
      }
    } else if (response.message) {
      errorMsg = `${prefix}${response.message}`;
    }

    setError(errorMsg);
    if (props.onError) props.onError(errorMsg);
  }

  function clearStatus() {
    setError(null);
    setSuccess(null);
    if (props.onError) props.onError(null);
    if (props.onSuccess) props.onSuccess(null);
  }

  function resetForm() {
    clearStatus();
    setGrade(emptyGrade);
    if (props.onClearInitial) props.onClearInitial();
  }

  return (
    <Paper sx={{ padding: "30px" }}>
      <Typography variant="h5">Manage Grade</Typography>
      <br />
      <Stack spacing={2}>
        <Select
          sx={{ minWidth: "300px" }}
          name="studentId"
          value={grade.studentId}
          onChange={handleChange}
          displayEmpty
        >
          <MenuItem value="" disabled>
            Select Student
          </MenuItem>
          {students &&
            students.map((s) => {
              return (
                <MenuItem
                  key={s.id}
                  value={s.id}
                >{`${s.firstName} ${s.lastName} (${s.id})`}</MenuItem>
              );
            })}
        </Select>
        <Select
          sx={{ minWidth: "300px" }}
          name="moduleCode"
          value={grade.moduleCode}
          onChange={handleChange}
          displayEmpty
        >
          <MenuItem value="" disabled>
            Select Module
          </MenuItem>
          {modules &&
            modules.map((m) => {
              return (
                <MenuItem key={m.code} value={m.code}>{`${m.code} ${m.name}`}</MenuItem>
              );
            })}
        </Select>
        <TextField
          label="Score"
          name="score"
          type="number"
          value={grade.score}
          onChange={handleChange}
          slotProps={{
            htmlInput: {
              min: 0,
              max: 100,
              step: 1
            }
          }}
        />
        <Stack direction="row" spacing={2}>
          <Button onClick={addRequest} variant="contained" color="primary">
            Add Grade
          </Button>
          <Button onClick={updateRequest} 
          variant="contained" 
          color="secondary"
          disabled={!grade.gradeId}>
            Update Grade
          </Button>
          <Button onClick={resetForm} variant="outlined">
            Reset
          </Button>
        </Stack>
      </Stack>
      <br />
      {error && <Alert color="error">{error}</Alert>}
      {success && <Alert color="success">{success}</Alert>}
    </Paper>
  );
}
export default AddGrade;