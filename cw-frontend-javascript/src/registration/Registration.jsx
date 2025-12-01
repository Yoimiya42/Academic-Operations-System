// src/pages/Registration.jsx

import React from "react";
import axios from "axios";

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
} from "@mui/material";

import App from "../App";
import { API_ENDPOINT } from "../config";

function Registration() {
  // --- Add Registration ---
  const [addUserName, setAddUserName] = React.useState("");
  const [addModuleCode, setAddModuleCode] = React.useState("");

  // --- Delete Registration ---
  const [delUserName, setDelUserName] = React.useState("");
  const [delModuleCode, setDelModuleCode] = React.useState("");
  // --- Query by Student ---
  const [studentUserName, setStudentUserName] = React.useState("");
  const [studentRegistrations, setStudentRegistrations] = React.useState([]);
  const [studentHasSearched, setStudentHasSearched] = React.useState(false);
  const [searchedStudentName, setSearchedStudentName] = React.useState("");
  // --- Query by Module ---
  const [queryModuleCode, setQueryModuleCode] = React.useState("");
  const [moduleRegistrations, setModuleRegistrations] = React.useState([]);
  const [moduleHasSearched, setModuleHasSearched] = React.useState(false);
  const [searchedModuleCode, setSearchedModuleCode] = React.useState("");


  const [error, setError] = React.useState(null);
  const [success, setSuccess] = React.useState(null);
  const [loading, setLoading] = React.useState(false);

  const closeError = () => setError(null);
  const closeSuccess = () => setSuccess(null);


  // === Add Registration ===
  function handleAddSubmit(e) {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!addUserName || !addModuleCode) {
      setError("（Add）User name and module code are all must-fill");
      return;
    }

    setLoading(true);

    axios
      .post(`${API_ENDPOINT}/registrations`, {
        userName: addUserName,
        moduleCode: addModuleCode,
      })
      .then(() => {
        setSuccess(
          `（Add）Registration creation success：userName = ${addUserName}, moduleCode = ${addModuleCode}`
        );
        setAddUserName("");
        setAddModuleCode("");
      })
      .catch((err) => {
        const msg =
          err.response?.data?.message ||
          err.message ||
          "（Add）Creating registration failed";
        setError(msg);
      })
      .finally(() => {
        setLoading(false);
      });
  }


  // === Delete Registration ===
  function handleDeleteSubmit(e) {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!delUserName || !delModuleCode) {
      setError("（Delete）User name and module code are all must have");
      return;
    }

    setLoading(true);

    axios
      .delete(`${API_ENDPOINT}/registrations`, {
        data: {
          userName: delUserName,
          moduleCode: delModuleCode,
        },
      })
      .then(() => {
        setSuccess(
          `（Delete）Registration deletion success: userName = ${delUserName}, moduleCode = ${delModuleCode}`
        );
        setDelUserName("");
        setDelModuleCode("");
      })
      .catch((err) => {
        const msg =
          err.response?.data?.message ||
          err.message ||
          "（Delete）Delete registration failed";
        setError(msg);
      })
      .finally(() => {
        setLoading(false);
      });
  }

  // === Get Registrations by Student ===
    function handleGetStudentRegistrations(e) {
      e.preventDefault();
      setStudentHasSearched(true);
      setError(null);
      setSuccess(null);

      if (!studentUserName) {
        setError("（Query Student）User name is required");
        return;
      }

      setLoading(true);

      axios
        .get(
          `${API_ENDPOINT}/registrations/student/${encodeURIComponent(
            studentUserName
          )}`
        )
        .then((res) => {
          const list = res.data || [];
          setStudentRegistrations(list);
          if (!list.length) {
            setSuccess(`No registrations found for student ${studentUserName}`);
          } else {
            setSuccess(
              `Found ${list.length} registrations for student ${studentUserName}`
            );
          }
          setSearchedStudentName(studentUserName);
        })
        .catch((err) => {
          const msg =
            err.response?.data?.message ||
            err.message ||
            "（Query Student）Failed to get registrations";
          setError(msg);
          setStudentHasSearched(false);
        })
        .finally(() => {
          setLoading(false);
        });
    }

    // === Get Registrations by Module ===
    function handleGetModuleRegistrations(e) {
      e.preventDefault();
      setModuleHasSearched(true);
      setError(null);
      setSuccess(null);

      if (!queryModuleCode) {
        setError("（Query Module）Module code is required");
        return;
      }

      setLoading(true);

      axios
        .get(
          `${API_ENDPOINT}/registrations/module/${encodeURIComponent(
            queryModuleCode
          )}`
        )
        .then((res) => {
          const list = res.data || [];
          setModuleRegistrations(list);
          if (!list.length) {
            setSuccess(`No students found for module ${queryModuleCode}`);
          } else {
            setSuccess(
              `Found ${list.length} registrations for module ${queryModuleCode}`
            );
          }
          setSearchedModuleCode(queryModuleCode);
        })
        .catch((err) => {
          const msg =
            err.response?.data?.message ||
            err.message ||
            "（Query Module）Failed to get registrations";
          setError(msg);
          setModuleHasSearched(false);
        })
        .finally(() => {
          setLoading(false);
        });
    }

    // helper to display each registration fairly robustly
    const renderRegistration = (reg, index) => {
      const student =
        reg.userName ||
        reg.studentUserName ||
        reg.student ||
        reg.studentId ||
        "student?";
      const module =
        reg.moduleCode || reg.module || reg.moduleName || "module?";

      return (
        <li key={index}>
          {student} - {module}
        </li>
      );
    };


  return (
    <App>
      {/* Breadcrumbs */}
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
        <Link underline="hover" color="inherit" href="/">
          Home
        </Link>
        <Typography sx={{ color: "text.primary" }}>Registration</Typography>
      </Breadcrumbs>

      {/* hint */}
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

      {/* ====== Add Registration form ====== */}
      <form onSubmit={handleAddSubmit}>
        <Grid container spacing={2} sx={{ maxWidth: 600, mb: 4 }}>
          <Grid item xs={12}>
            <Typography variant="h6">Add Registration</Typography>
          </Grid>

          <Grid item xs={12} sm={6}>
            <TextField
              label="User Name"
              fullWidth
              value={addUserName}
              onChange={(e) => setAddUserName(e.target.value)}
            />
          </Grid>

          <Grid item xs={12} sm={6}>
            <TextField
              label="Module Code"
              fullWidth
              value={addModuleCode}
              onChange={(e) => setAddModuleCode(e.target.value)}
            />
          </Grid>

          <Grid item xs={12}>
            <Button type="submit" variant="contained" disabled={loading}>
              {loading ? "Saving..." : "Add Registration"}
            </Button>
          </Grid>
        </Grid>
      </form>

      <Divider sx={{ my: 2 }} />

      {/* ====== Delete Registration Form ====== */}
      <form onSubmit={handleDeleteSubmit}>
        <Grid container spacing={2} sx={{ maxWidth: 600 }}>
          <Grid item xs={12}>
            <Typography variant="h6" color="error">
              Delete Registration
            </Typography>
          </Grid>

          <Grid item xs={12} sm={6}>
            <TextField
              label="User Name"
              fullWidth
              value={delUserName}
              onChange={(e) => setDelUserName(e.target.value)}
            />
          </Grid>

          <Grid item xs={12} sm={6}>
            <TextField
              label="Module Code"
              fullWidth
              value={delModuleCode}
              onChange={(e) => setDelModuleCode(e.target.value)}
            />
          </Grid>

          <Grid item xs={12}>
            <Button
              type="submit"
              variant="contained"
              color="error"
              disabled={loading}
            >
              {loading ? "Deleting..." : "Delete Registration"}
            </Button>
          </Grid>
        </Grid>
      </form>

      <Divider sx={{ my: 2 }} />

      {/* ====== Get Registrations by Student ====== */}
      <form onSubmit={handleGetStudentRegistrations}>
              <Grid container spacing={2} sx={{ maxWidth: 600, mb: 4 }}>
                <Grid item xs={12}>
                  <Typography variant="h6">Query Registrations by Student</Typography>
                </Grid>

                <Grid item xs={12} sm={8}>
                  <TextField
                    label="User Name"
                    fullWidth
                    value={studentUserName}
                    onChange={(e) => setStudentUserName(e.target.value)}
                  />
                </Grid>

                <Grid item xs={12} sm={4}>
                  <Button
                    type="submit"
                    variant="outlined"
                    fullWidth
                    disabled={loading}
                    sx={{ height: "100%" }}
                  >
                    {loading ? "Loading..." : "Search"}
                  </Button>
                </Grid>

                {studentHasSearched && studentRegistrations.length > 0 && (
                  <Grid item xs={12}>
                    <Typography variant="subtitle1">
                      Registrations for {searchedStudentName}
                    </Typography>
                    <ul>{studentRegistrations.map(renderRegistration)}</ul>
                  </Grid>
                )}
                {studentHasSearched && studentRegistrations.length === 0 && (
                  <Grid item xs={12}>
                    <Typography variant="subtitle1">
                      No registrations found for {searchedStudentName}
                    </Typography>
                  </Grid>
                )}
                {!studentHasSearched && (
                    <Grid item xs={12}>
                        <Typography variant="subtitle1">
                            Student not found or empty
                        </Typography>
                    </Grid>
                )}

              </Grid>
            </form>

            <Divider sx={{ my: 2 }} />

            {/* ====== Get Registrations by Module ====== */}
            <form onSubmit={handleGetModuleRegistrations}>
              <Grid container spacing={2} sx={{ maxWidth: 600, mb: 4 }}>
                <Grid item xs={12}>
                  <Typography variant="h6">Query Registrations by Module</Typography>
                </Grid>

                <Grid item xs={12} sm={8}>
                  <TextField
                    label="Module Code"
                    fullWidth
                    value={queryModuleCode}
                    onChange={(e) => setQueryModuleCode(e.target.value)}
                  />
                </Grid>

                <Grid item xs={12} sm={4}>
                  <Button
                    type="submit"
                    variant="outlined"
                    fullWidth
                    disabled={loading}
                    sx={{ height: "100%" }}
                  >
                    {loading ? "Loading..." : "Search"}
                  </Button>
                </Grid>

                {moduleHasSearched && moduleRegistrations.length > 0 && (
                  <Grid item xs={12}>
                    <Typography variant="subtitle1">
                      Registrations for module {searchedModuleCode}
                    </Typography>
                    <ul>{moduleRegistrations.map(renderRegistration)}</ul>
                  </Grid>
                )}
                {moduleHasSearched && moduleRegistrations.length === 0 && (
                                  <Grid item xs={12}>
                                    <Typography variant="subtitle1">
                                      No registrations found for {searchedModuleCode}
                                    </Typography>
                                  </Grid>
                )}
                {!moduleHasSearched && (
                                   <Grid item xs={12}>
                                     <Typography variant="subtitle1">
                                       Module not found or empty
                                     </Typography>
                                   </Grid>
                )}
              </Grid>
      </form>
    </App>
  );
}

export default Registration;
