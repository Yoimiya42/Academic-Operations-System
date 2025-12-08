import App from "../App";
import { API_ENDPOINT } from "../config";
import { API } from "../api/endpoints";
import React, { useState } from "react";
import axios from "axios";
import request from "../api/request";
import { Alert, AlertTitle, Breadcrumbs, Button, Grid, Link, Typography } from "@mui/material";


function BatchByExcel() {
  const [file, setFile] = useState(null);
  const [message, setMessage] = useState("");
  const [errors, setErrors] = useState([]);
  const [showAllErrors, setShowAllErrors] = useState(false);

  const token = localStorage.getItem("token");

  function handleFileChange(event) {
      setFile(event.target.files[0]);
  }
  const handleUpload = async () => {
    if (!file) {
      setMessage("Please choose a file.");
      return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
      const res = await request.post(
        `${API.ADMIN.EXCEL_UPLOAD}`,
        formData,
        { headers: { "Content-Type": "multipart/form-data" } }
      );

      const result = res.data;
      setMessage(
        `Successfully processed ${result.successCount} rows with ${result.errorCount} errors.`
      );
      setErrors(result.errors || []);
      setShowAllErrors(false);

    } catch (err) {
      console.error("Upload error:", err);

      if (err.response) {
        // Server responded with a non-2xx status (e.g. 400, 500)
        console.log("Status:", err.response.status);
        console.log("Data:", err.response.data);

        setMessage(
          `Upload failed (${err.response.status}): ${
            typeof err.response.data === "string"
              ? err.response.data
              : JSON.stringify(err.response.data)
          }`
        );
      } else if (err.request) {
        // Request was sent but no response
        console.log("No response:", err.request);
        setMessage("Upload failed: no response from server.");
      } else {
        // Something else (config, JS error, etc.)
        console.log("Error:", err.message);
        setMessage(`Upload failed: ${err.message}`);
      }

      setErrors([]);
    }

  };

  return (
    <App>
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
                    <Link underline="hover" color="inherit" href="/Home">
                      Home
                    </Link>
                    <Typography sx={{ color: "text.primary" }}>BatchGradesByExcel</Typography>
      </Breadcrumbs>
      <Grid container spacing={2} sx={{ p: 2 }}>
        <Grid item xs={12}>
          <Typography variant="h6">
            Upload Excel file
          </Typography>
        </Grid>

        <Grid item xs={12}>
          <input
            type="file"
            accept=".xlsx,.xls"
            onChange={handleFileChange}
          />
        </Grid>

        <Grid item xs={12}>
          <Button variant="contained" onClick={handleUpload}>
            Upload & Process
          </Button>
        </Grid>

        {message && (
          <Grid item xs={12}>
            <Typography>{message}</Typography>
          </Grid>
        )}
      </Grid>
      {message && (
        <Grid item xs={12}>
          <Alert severity={errors.length > 0 ? "warning" : "success"}>
            {message}
          </Alert>
        </Grid>
      )}

      {errors.length > 0 && (
        <Grid item xs={12}>
          <Alert severity="warning">
            <AlertTitle>Some rows were ignored</AlertTitle>
            <ul style={{ margin: 0, paddingLeft: "1.2rem" }}>
              {errors.map((err, idx) => (
                <li key={idx}>{err}</li>
              ))}
            </ul>
          </Alert>
        </Grid>
      )}
     <Grid container spacing={2} sx={{ p: 2 }}>
                     <Grid item xs={12}>
                       <Button
                         variant="contained"
                         component="a"
                         href={`${API_ENDPOINT}${API.ADMIN.EXCEL_TEMPLATE}?token=${token}`}
                       >
                         Download Excel Template
                       </Button>
                     </Grid>
     </Grid>
    </App>
  );
}

export default BatchByExcel;
