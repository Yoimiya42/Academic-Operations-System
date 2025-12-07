import React from "react";
import request from "../api/request";
import {
  Alert,
  Breadcrumbs,
  Button,
  Collapse,
  Grid,
  IconButton,
  Link,
  MenuItem,
  Select,
  Stack,
  Typography,
} from "@mui/material";
import DeleteIcon from "@mui/icons-material/Delete";
import EditIcon from "@mui/icons-material/Edit";
import App from "../App";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";
import AddGrade from "./AddGrade";

function GradeRow({ grade, onEdit, onDelete }) {
  return (
    <Grid
      key={grade.gradeId}
      container
      style={{
        padding: "10px 0",
        borderBottom: "1px solid #eee",
        alignItems: "center",
      }}
    >
      <Grid item xs={1}>{grade.gradeId}</Grid>
      <Grid item xs={3}>
        {grade.studentName} ({grade.studentId})
      </Grid>
      <Grid item xs={3}>
        {grade.moduleName} ({grade.moduleCode})
      </Grid>
      <Grid item xs={2}>{grade.score}</Grid>
      <Grid item xs={3}>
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
      </Grid>
    </Grid>
  );
}

function Grades() {
  const [grades, setGrades] = React.useState([]);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState();
  const [filters, setFilters] = React.useState({ studentId: "", moduleCode: "" });
  const [selectedGrade, setSelectedGrade] = React.useState();

  const [students, setStudents] = React.useState([]);
  const [modules, setModules] = React.useState([]);

  React.useEffect(() => {
    updateGrades();

    request
      .get(`${API_ENDPOINT}${API.ADMIN.SDR_STUDENTS}`)
      .then((res) => {
        setStudents(res.data._embedded.students || []);
      })
      .catch(() => setError("Failed to load students list"));

    request
      .get(`${API_ENDPOINT}${API.ADMIN.SDR_MODULES}`)
      .then((res) => {
        setModules(res.data._embedded.modules || []);
      })
      .catch(() => setError("Failed to load modules list"));
  }, []);

  function updateGrades(filterOverride) {
    setError(null);
    setSuccess(null);

    const params = {};
    const filter = filterOverride || filters;

    if (filter.studentId) params.studentId = filter.studentId;
    if (filter.moduleCode) params.moduleCode = filter.moduleCode;

    request
      .get(`${API_ENDPOINT}${API.ADMIN.GRADES}`, { params })
      .then((response) => {
        setGrades(response.data?.data ?? []);
      })
      .catch(() => {
        setError("Failed to load grades");
        setGrades([]);
      });
  }

  function handleDelete(id) {
    setError(null);
    setSuccess(null);

    request
      .delete(`${API_ENDPOINT}${API.ADMIN.GRADE(id)}`)
      .then(() => {
        setSuccess(`Grade ${id} deleted successfully.`);
        updateGrades();
      })
      .catch(() => {
        setError("Delete failed");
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

  return (
    <App>
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
        <Link underline="hover" color="inherit" href="/Home">
          Home
        </Link>
        <Typography sx={{ color: "text.primary" }}>Grades</Typography>
      </Breadcrumbs>

      {/* Error / Success Alerts */}
      <Collapse in={!!error}>
        <Alert severity="error" onClose={() => setError(null)} sx={{ mb: 2 }}>
          {error}
        </Alert>
      </Collapse>
      <Collapse in={!!success}>
        <Alert severity="success" onClose={() => setSuccess(null)} sx={{ mb: 2 }}>
          {success}
        </Alert>
      </Collapse>

      <Typography variant="h5" gutterBottom>
        Grade List
      </Typography>

      {/* Filters Section */}
      <Stack direction={{ xs: "column", md: "row" }} spacing={2} sx={{ mb: 2 }}>
        
        {/* Student Select Dropdown */}
        <Select
          name="studentId"
          value={filters.studentId}
          onChange={handleFilterChange}
          displayEmpty
          sx={{ minWidth: "250px" }}
        >
          <MenuItem value="">
            <em>All Students</em>
          </MenuItem>
          {students.map((s) => (
            <MenuItem key={s.id} value={s.id}>
              {`${s.firstName} ${s.lastName} (${s.id})`}
            </MenuItem>
          ))}
        </Select>

        {/* Module Select Dropdown */}
        <Select
          name="moduleCode"
          value={filters.moduleCode}
          onChange={handleFilterChange}
          displayEmpty
          sx={{ minWidth: "250px" }}
        >
          <MenuItem value="">
            <em>All Modules</em>
          </MenuItem>
          {modules.map((m) => (
            <MenuItem key={m.code} value={m.code}>
              {`${m.code} ${m.name}`}
            </MenuItem>
          ))}
        </Select>

        {/* Buttons */}
        <Stack direction="row" spacing={1} alignItems="center">
          <Button variant="contained" onClick={applyFilters}>
            Apply Filters
          </Button>
          <Button variant="outlined" onClick={clearFilters}>
            Clear
          </Button>
        </Stack>
      </Stack>

      {/* Grades Table */}
      {!error && grades.length < 1 && <Alert color="warning">No grades</Alert>}

      {grades.length > 0 && (
        <>
          <Grid
            container
            style={{
              padding: "10px 0",
              borderBottom: "2px solid black",
              fontWeight: "bold",
            }}
          >
            <Grid item xs={1}>ID</Grid>
            <Grid item xs={3}>Student</Grid>
            <Grid item xs={3}>Module</Grid>
            <Grid item xs={2}>Score</Grid>
            <Grid item xs={3}>Actions</Grid>
          </Grid>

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
