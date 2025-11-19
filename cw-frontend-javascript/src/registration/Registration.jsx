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
  // --- Add Registration 表单状态 ---
  const [addUserName, setAddUserName] = React.useState("");
  const [addModuleCode, setAddModuleCode] = React.useState("");

  // --- Delete Registration 表单状态 ---
  const [delUserName, setDelUserName] = React.useState("");
  const [delModuleCode, setDelModuleCode] = React.useState("");

  // 统一的提示状态（两个表单共用）
  const [error, setError] = React.useState(null);
  const [success, setSuccess] = React.useState(null);
  const [loading, setLoading] = React.useState(false);

  const closeError = () => setError(null);
  const closeSuccess = () => setSuccess(null);

  // === Add Registration 提交 ===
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
      .post(
        `${API_ENDPOINT}/registrations`,
        null,
        {
          params: {
            userName: addUserName,
            moduleCode: addModuleCode,
          },
        }
      )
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

  // === Delete Registration 提交 ===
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
        params: {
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
    </App>
  );
}

export default Registration;
