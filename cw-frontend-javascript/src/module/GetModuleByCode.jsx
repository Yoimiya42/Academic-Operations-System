import React from "react";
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

function GetModuleByCode() {
  const [code, setCode] = React.useState("");
  const [module, setModule] = React.useState(null);
  const [error, setError] = React.useState();

  function findModule() {
    if (!code) {
      setError("Please enter a Module Code to search.");
      setModule(null);
      return;
    }
    setError(null);
    setModule(null);

    request
      .get(`${API_ENDPOINT}${API.ADMIN.SDR_MODULES}/${code.toUpperCase()}`) 
      .then((response) => {
        setModule(response.data);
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
      <Typography variant="h5">Find Module by Code</Typography>
      <br />
      <Box sx={{ display: "flex", gap: 2, alignItems: "center" }}>
        <TextField
          label="Enter Module Code"
          value={code}
          onChange={(e) => setCode(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && findModule()} 
        />
        <Button onClick={findModule} variant="contained">
          Find
        </Button>
      </Box>
      <br />

      <Collapse in={!!error}>
        <Alert severity="error" onClose={() => setError(null)} sx={{ mb: 2 }}>
          {error}
        </Alert>
      </Collapse>

      {module && (
        <Box sx={{ marginTop: 2 }}>
          <Typography variant="h6">Module Found:</Typography>
          <Grid
            container
            style={{
              padding: "10px 0",
              fontWeight: "bold",
              borderBottom: "1px solid #ccc",
            }}
          >
            <Grid item xs={3}>Code</Grid>
            <Grid item xs={6}>Name</Grid>
            <Grid item xs={2}>Is MNC</Grid>
            <Grid item xs={1}>-</Grid>
          </Grid>
          <Grid
            container
            style={{
              padding: "10px 0",
              backgroundColor: "#f9f9f9",
              alignItems: "center",
            }}
          >
            <Grid item xs={3}>{module.code}</Grid>
            <Grid item xs={6}>{module.name}</Grid>
            <Grid item xs={2}>{module.mnc ? "Yes" : "No"}</Grid>
            <Grid item xs={1}>-</Grid>
          </Grid>
        </Box>
      )}
    </Paper>
  );
}

export default GetModuleByCode;