// src/pages/BatchByExcel.jsx

import React from "react";
import { Button, Grid } from "@mui/material";
import App from "../App";
import { API_ENDPOINT } from "../config";

function TemplateExcelDownload() {
  return (
    <App>
      <Grid container spacing={2} sx={{ p: 2 }}>
        <Grid item>
          <Button
            variant="contained"
            component="a"
            href={`${API_ENDPOINT}/excel-to-grades/excel-template`}
          >
            Download Excel Template
          </Button>
        </Grid>
      </Grid>
    </App>
  );
}

export default TemplateExcelDownload;
