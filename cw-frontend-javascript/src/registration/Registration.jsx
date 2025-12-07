import React from "react";
import request from "../api/request";
import {
  Breadcrumbs,
  Link,
  Typography,
  Alert,
  Grid,
  TextField,
  Button,
  Collapse,
  Divider,
  Autocomplete,
} from "@mui/material";

import App from "../App";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

function Registration() {
  // ── Form States (now using full objects) ─────────────────────────────────
  const [addStudent, setAddStudent] = React.useState(null);
  const [addModule, setAddModule] = React.useState(null);

  const [delStudent, setDelStudent] = React.useState(null);
  const [delModule, setDelModule] = React.useState(null);

  const [queryStudent, setQueryStudent] = React.useState(null);
  const [studentRegistrations, setStudentRegistrations] = React.useState([]);
  const [studentHasSearched, setStudentHasSearched] = React.useState(false);
  const [searchedStudentName, setSearchedStudentName] = React.useState("");

  const [queryModule, setQueryModule] = React.useState(null);
  const [moduleRegistrations, setModuleRegistrations] = React.useState([]);
  const [moduleHasSearched, setModuleHasSearched] = React.useState(false);
  const [searchedModuleCode, setSearchedModuleCode] = React.useState("");

  // ── Dropdown Data ───────────────────────────────────────────────────────
  const [students, setStudents] = React.useState([]);
  const [modules, setModules] = React.useState([]);

  // ── Alerts & Loading ─────────────────────────────────────────────────────
  const [error, setError] = React.useState(null);
  const [success, setSuccess] = React.useState(null);
  const [loading, setLoading] = React.useState(false);

  const closeError = () => setError(null);
  const closeSuccess = () => setSuccess(null);

  // ── Load students & modules once ────────────────────────────────────────
  React.useEffect(() => {
    request.get(`${API_ENDPOINT}${API.ADMIN.SDR_STUDENTS}`)
      .then(res => setStudents(res.data._embedded?.students || []))
      .catch(() => setStudents([]));

    request.get(`${API_ENDPOINT}${API.ADMIN.SDR_MODULES}`)
      .then(res => setModules(res.data._embedded?.modules || []))
      .catch(() => setModules([]));
  }, []);

  // ── Add Registration ─────────────────────────────────────────────────────
  const handleAddSubmit = (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!addStudent || !addModule) {
      setError("(Add) Please select both a student and a module");
      return;
    }

    setLoading(true);
    request.post(`${API_ENDPOINT}${API.ADMIN.REGISTRATIONS}`, {
      userName: addStudent.userName,
      moduleCode: addModule.code,
    })
      .then(() => {
        setSuccess(`(Add) Registration added: ${addStudent.userName} - ${addModule.code}`);
        setAddStudent(null);
        setAddModule(null);
      })
      .catch((err) => setError(err.response?.data?.message || "(Add) Failed to create registration"))
      .finally(() => setLoading(false));
  };

  // ── Delete Registration ──────────────────────────────────────────────────
  const handleDeleteSubmit = (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!delStudent || !delModule) {
      setError("(Delete) Please select both a student and a module");
      return;
    }

    setLoading(true);
    request.delete(`${API_ENDPOINT}${API.ADMIN.REGISTRATIONS}`, {
      data: {
        userName: delStudent.userName,
        moduleCode: delModule.code,
      },
    })
      .then(() => {
        setSuccess(`(Delete) Registration removed: ${delStudent.userName} - ${delModule.code}`);
        setDelStudent(null);
        setDelModule(null);
      })
      .catch((err) => setError(err.response?.data?.message || "(Delete) Failed to delete registration"))
      .finally(() => setLoading(false));
  };

  // ── Query by Student ─────────────────────────────────────────────────────
  const handleGetStudentRegistrations = (e) => {
    e.preventDefault();
    setStudentHasSearched(true);
    setError(null);
    setSuccess(null);

    if (!queryStudent) {
      setError("(Query Student) Please select a student");
      return;
    }

    setLoading(true);
    request.get(`${API_ENDPOINT}${API.ADMIN.STUDENT_REGISTRATIONS(encodeURIComponent(queryStudent.userName))}`)
      .then((res) => {
        const list = res.data || [];
        setStudentRegistrations(list);
        setSearchedStudentName(queryStudent.userName);
        setSuccess(list.length
          ? `Found ${list.length} registration(s)`
          : `No registrations for ${queryStudent.userName}`);
      })
      .catch((err) => {
        setError(err.response?.data?.message || "Failed to fetch student registrations");
        setStudentHasSearched(false);
      })
      .finally(() => setLoading(false));
  };

  // ── Query by Module ──────────────────────────────────────────────────────
  const handleGetModuleRegistrations = (e) => {
    e.preventDefault();
    setModuleHasSearched(true);
    setError(null);
    setSuccess(null);

    if (!queryModule) {
      setError("(Query Module) Please select a module");
      return;
    }

    setLoading(true);
    request.get(`${API_ENDPOINT}${API.ADMIN.MODULE_REGISTRATIONS(encodeURIComponent(queryModule.code))}`)
      .then((res) => {
        const list = res.data || [];
        setModuleRegistrations(list);
        setSearchedModuleCode(queryModule.code);
        setSuccess(list.length
          ? `Found ${list.length} registration(s)`
          : `No registrations for module ${queryModule.code}`);
      })
      .catch((err) => {
        setError(err.response?.data?.message || "Failed to fetch module registrations");
        setModuleHasSearched(false);
      })
      .finally(() => setLoading(false));
  };

  const renderRegistration = (reg, idx) => {
    const student = reg.userName || reg.studentUserName || "student?";
    const module = reg.moduleCode || reg.moduleName || "module?";
    return <li key={idx}>{student} — {module}</li>;
  };

  return (
    <App>
      <Breadcrumbs sx={{ mb: 3 }}>
        <Link underline="hover" color="inherit" href="/Home">Home</Link>
        <Typography color="text.primary">Registration</Typography>
      </Breadcrumbs>

      <Collapse in={!!error}>
        <Alert severity="error" onClose={closeError} sx={{ mb: 2 }}>{error}</Alert>
      </Collapse>
      <Collapse in={!!success}>
        <Alert severity="success" onClose={closeSuccess} sx={{ mb: 2 }}>{success}</Alert>
      </Collapse>

      {/* ==================== ADD REGISTRATION ==================== */}
      <form onSubmit={handleAddSubmit}>
        <Grid container spacing={2} sx={{ maxWidth: 700, mb: 4 }}>
          <Grid item xs={12}><Typography variant="h6">Add Registration</Typography></Grid>

          <Grid item xs={12} sm={6}>
            <Autocomplete
              options={students}
              getOptionLabel={(option) => option.userName || ""}
              isOptionEqualToValue={(option, value) => option.userName === value?.userName}
              value={addStudent}
              onChange={(_, newValue) => setAddStudent(newValue)}
              renderInput={(params) => <TextField {...params} label="Student" fullWidth />}
            />
          </Grid>

          <Grid item xs={12} sm={6}>
            <Autocomplete
              options={modules}
              getOptionLabel={(option) => option ? `${option.code} - ${option.name}` : ""}
              isOptionEqualToValue={(option, value) => option.code === value?.code}
              value={addModule}
              onChange={(_, newValue) => setAddModule(newValue)}
              renderInput={(params) => <TextField {...params} label="Module" fullWidth />}
            />
          </Grid>

          <Grid item xs={12}>
            <Button type="submit" variant="contained" disabled={loading}>
              {loading ? "Adding..." : "Add Registration"}
            </Button>
          </Grid>
        </Grid>
      </form>

      <Divider sx={{ my: 4 }} />

      {/* ==================== DELETE REGISTRATION ==================== */}
      <form onSubmit={handleDeleteSubmit}>
        <Grid container spacing={2} sx={{ maxWidth: 700, mb: 4 }}>
          <Grid item xs={12}><Typography variant="h6" color="error">Delete Registration</Typography></Grid>

          <Grid item xs={12} sm={6}>
            <Autocomplete
              options={students}
              getOptionLabel={(option) => option.userName || ""}
              isOptionEqualToValue={(o, v) => o.userName === v?.userName}
              value={delStudent}
              onChange={(_, v) => setDelStudent(v)}
              renderInput={(params) => <TextField {...params} label="Student" fullWidth />}
            />
          </Grid>

          <Grid item xs={12} sm={6}>
            <Autocomplete
              options={modules}
              getOptionLabel={(option) => option ? `${option.code} - ${option.name}` : ""}
              isOptionEqualToValue={(o, v) => o.code === v?.code}
              value={delModule}
              onChange={(_, v) => setDelModule(v)}
              renderInput={(params) => <TextField {...params} label="Module" fullWidth />}
            />
          </Grid>

          <Grid item xs={12}>
            <Button type="submit" variant="contained" color="error" disabled={loading}>
              {loading ? "Deleting..." : "Delete Registration"}
            </Button>
          </Grid>
        </Grid>
      </form>

      <Divider sx={{ my: 4 }} />

      {/* ==================== QUERY BY STUDENT ==================== */}
      <form onSubmit={handleGetStudentRegistrations}>
        <Grid container spacing={2} sx={{ maxWidth: 700, mb: 4 }}>
          <Grid item xs={12}><Typography variant="h6">Registrations by Student</Typography></Grid>

          <Grid item xs={12} sm={6}>
            <Autocomplete
              options={students}
              getOptionLabel={(option) => option.userName || ""}
              isOptionEqualToValue={(o, v) => o.userName === v?.userName}
              value={queryStudent}
              onChange={(_, v) => setQueryStudent(v)}
              renderInput={(params) => <TextField {...params} label="Student" fullWidth />}
            />
          </Grid>

          <Grid item xs={12} sm={6} alignSelf="end">
            <Button type="submit" variant="outlined" disabled={loading}>
              {loading ? "Loading..." : "Search"}
            </Button>
          </Grid>

          {studentHasSearched && (
            <Grid item xs={12}>
              {studentRegistrations.length > 0 ? (
                <>
                  <Typography variant="subtitle1" gutterBottom>
                    Registrations for {searchedStudentName}
                  </Typography>
                  <ul>{studentRegistrations.map(renderRegistration)}</ul>
                </>
              ) : (
                <Typography variant="subtitle1">
                  No registrations found for {searchedStudentName}
                </Typography>
              )}
            </Grid>
          )}
        </Grid>
      </form>

      <Divider sx={{ my: 4 }} />

      {/* ==================== QUERY BY MODULE ==================== */}
      <form onSubmit={handleGetModuleRegistrations}>
        <Grid container spacing={2} sx={{ maxWidth: 700, mb: 4 }}>
          <Grid item xs={12}><Typography variant="h6">Registrations by Module</Typography></Grid>

          <Grid item xs={12} sm={6}>
            <Autocomplete
              options={modules}
              getOptionLabel={(option) => option ? `${option.code} - ${option.name}` : ""}
              isOptionEqualToValue={(o, v) => o.code === v?.code}
              value={queryModule}
              onChange={(_, v) => setQueryModule(v)}
              renderInput={(params) => <TextField {...params} label="Module" fullWidth />}
            />
          </Grid>

          <Grid item xs={12} sm={6} alignSelf="end">
            <Button type="submit" variant="outlined" disabled={loading}>
              {loading ? "Loading..." : "Search"}
            </Button>
          </Grid>

          {moduleHasSearched && (
            <Grid item xs={12}>
              {moduleRegistrations.length > 0 ? (
                <>
                  <Typography variant="subtitle1" gutterBottom>
                    Registrations for module {searchedModuleCode}
                  </Typography>
                  <ul>{moduleRegistrations.map(renderRegistration)}</ul>
                </>
              ) : (
                <Typography variant="subtitle1">
                  No registrations found for module {searchedModuleCode}
                </Typography>
              )}
            </Grid>
          )}
        </Grid>
      </form>
    </App>
  );
}

export default Registration;