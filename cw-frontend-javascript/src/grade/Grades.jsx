import React from "react";
import axios from "axios";
import {
  Alert,
  Breadcrumbs,
  Button,
  Collapse,
  Grid2,
  IconButton,
  Link,
  Stack,
  TextField,
  Typography,
} from "@mui/material";
import DeleteIcon from "@mui/icons-material/Delete";
import EditIcon from "@mui/icons-material/Edit";
import App from "../App";
import { API_ENDPOINT } from "../config";
import AddGrade from "./AddGrade";

function GradeRow({ grade, onEdit, onDelete }) {
  return (
    <Grid2
      key={grade.gradeId}
      container
      style={{
        padding: "10px 0",
        borderBottom: "1px solid #eee",
        alignItems: "center",
      }}
    >
      <Grid2 item xs={1}>
        {grade.gradeId}
      </Grid2>
      <Grid2 item xs={3}>
        {grade.studentName} ({grade.studentId})
      </Grid2>
      <Grid2 item xs={3}>
        {grade.moduleName} ({grade.moduleCode})
      </Grid2>
      <Grid2 item xs={2}>
        {grade.score}
      </Grid2>
      <Grid2 item xs={3}>
        <Stack direction="row" spacing={1}>
          <Button
            variant="outlined"
            size="small"
            startIcon={<EditIcon />}
            onClick={() => onEdit(grade)}
          >
            Edit
          </Button>
          <IconButton
            aria-label="delete grade"
            color="error"
            onClick={() => onDelete(grade.gradeId)}
          >
            <DeleteIcon />
          </IconButton>
        </Stack>
      </Grid2>
    </Grid2>
  );
}

function Grades() {
  const [grades, setGrades] = React.useState([]);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState();
  const [filters, setFilters] = React.useState({ studentId: "", moduleCode: "" });
  const [selectedGrade, setSelectedGrade] = React.useState();

  React.useEffect(() => {
    updateGrades();
  }, []);

  function updateGrades(filterOverride) {
    setError(null);
    setSuccess(null);

    const params = {};
    const filter = filterOverride || filters;
    if (filter.studentId) params.studentId = filter.studentId;
    if (filter.moduleCode) params.moduleCode = filter.moduleCode;

    axios
      .get(`${API_ENDPOINT}/grades`, { params })
      .then((response) => {
        setGrades(response.data?.data ?? []);
      })
      .catch((response) => {
        setError(response.message);
        setGrades([]);
      });
  }

  function handleDelete(id) {
    setError(null);
    setSuccess(null);

    axios
      .delete(`${API_ENDPOINT}/grades/${id}`)
      .then(() => {
        setSuccess(`Grade ${id} deleted successfully.`);
        updateGrades();
      })
      .catch((response) => {
        setError(response.message);
      });
  }

  function handleFilterChange(event) {
    const { name, value } = event.target;
    setFilters({ ...filters, [name]: value });
  }

  function applyFilters() {
    updateGrades(filters);
  }

  function clearFilters() {
    const empty = { studentId: "", moduleCode: "" };
    setFilters(empty);
    updateGrades(empty);
  }

  const closeError = () => setError(null);
  const closeSuccess = () => setSuccess(null);

  return (
    <App>
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
        <Link underline="hover" color="inherit" href="/Home">
          Home
        </Link>
        <Typography sx={{ color: "text.primary" }}>Grades</Typography>
      </Breadcrumbs>

      <Collapse in={!!error}>
        <Alert severity="error" onClose={closeError} sx={{ mb: 2 }}>
          {error}
        </Alert>
      </Collapse>
      <Collapse in={!!success}>
        <Alert severity="success" onClose={closeSuccess} sx={{ mb: 2 }}>
          {success}
        </Alert>
      </Collapse>

      <Typography variant="h5" gutterBottom>
        Grade List
      </Typography>

      <Stack direction={{ xs: "column", md: "row" }} spacing={2} sx={{ mb: 2 }}>
        <TextField
          label="Filter by Student ID"
          name="studentId"
          type="number"
          value={filters.studentId}
          onChange={handleFilterChange}
        />
        <TextField
          label="Filter by Module Code"
          name="moduleCode"
          value={filters.moduleCode}
          onChange={handleFilterChange}
        />
        <Stack direction="row" spacing={1} alignItems="center">
          <Button variant="contained" onClick={applyFilters}>
            Apply Filters
          </Button>
          <Button variant="outlined" onClick={clearFilters}>
            Clear
          </Button>
        </Stack>
      </Stack>

      {!error && grades.length < 1 && <Alert color="warning">No grades</Alert>}
      {grades.length > 0 && (
        <>
          <Grid2
            container
            style={{
              padding: "10px 0",
              borderBottom: "2px solid black",
              fontWeight: "bold",
            }}
          >
            <Grid2 item xs={1}>
              ID
            </Grid2>
            <Grid2 item xs={3}>
              Student
            </Grid2>
            <Grid2 item xs={3}>
              Module
            </Grid2>
            <Grid2 item xs={2}>
              Score
            </Grid2>
            <Grid2 item xs={3}>
              Actions
            </Grid2>
          </Grid2>
          {grades.map((g) => (
            <GradeRow
              key={g.gradeId}
              grade={g}
              onEdit={setSelectedGrade}
              onDelete={handleDelete}
            />
          ))}
        </>
      )}
      <br />
      <br />
      <AddGrade
        update={updateGrades}
        onError={setError}
        onSuccess={setSuccess}
        initialGrade={selectedGrade}
        onClearInitial={() => setSelectedGrade(null)}
      />
    </App>
  );
}

export default Grades;