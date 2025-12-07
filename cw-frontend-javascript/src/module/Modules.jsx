import React from "react";
import axios from "axios";
import request from "../api/request.js";
import {
  Breadcrumbs,
  Link,
  Typography,
  Alert,
  Grid,
  IconButton, 
  Collapse,
} from "@mui/material";
import DeleteIcon from "@mui/icons-material/Delete";
import App from "../App.jsx";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config.js";
import AddModule from "./AddModule.jsx";
import GetModuleByCode from "./GetModuleByCode.jsx"; 
import AverageGrade from "./AverageGrade.jsx";

function Modules() {
  const [modules, setModules] = React.useState([]);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState(); 

  React.useEffect(() => {
    updateModules();
  }, []);

  function updateModules() {
    request
      .get(`${API_ENDPOINT}${API.ADMIN.SDR_MODULES}`)
      .then((response) => {
        if (response.data && response.data._embedded) {
          setModules(response.data._embedded.modules);
        } else {
          setModules([]);
        }
      })
      .catch((response) => {
        setError(response.message);
        setModules([]);
      });
  }

  /**
   * Add Delete.
   * @param {string} code module code (primary key)
   */
  function handleDelete(code) {
    setError(null);
    setSuccess(null);

    request
      .delete(`${API_ENDPOINT}${API.ADMIN.SDR_MODULES}/${code}`)
      .then(() => {
        setSuccess(`Module ${code} deleted successfully.`);
        updateModules(); 
      })
      .catch((response) => {
        setError(response.message);
      });
  }

  const closeError = () => setError(null);
  const closeSuccess = () => setSuccess(null);

  return (
    <App>
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
        <Link underline="hover" color="inherit" href="/Home">
          Home
        </Link>
        <Typography sx={{ color: "text.primary" }}>Modules</Typography>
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

      <Typography variant="h4" gutterBottom>
        Module List
      </Typography>
      {!error && modules.length < 1 && (
        <Alert color="warning">No modules</Alert>
      )}
      {modules.length > 0 && (
        <>
          <Grid
            container
            style={{
              padding: "10px 0",
              borderBottom: "2px solid black",
              fontWeight: "bold",
            }}
          >
            <Grid item xs={2}> 
              Module Code
            </Grid>
            <Grid item xs={4}> 
              Module Name
            </Grid>
            <Grid item xs={3}>
              Teacher Username
            </Grid>
            <Grid item xs={2}>
              Is MNC
            </Grid>
            <Grid item xs={1}>
              Actions
            </Grid>
          </Grid>
          {modules.map((m) => {
            return (
              <Grid
                container
                key={m.code}
                style={{
                  padding: "10px 0",
                  borderBottom: "1px solid #eee",
                  alignItems: "center",
                }}
              >
                <Grid item xs={2}>
                  {m.code}
                </Grid>
                <Grid item xs={4}>
                  {m.name}
                </Grid>
                <Grid item xs={3}>
                  {m.teacherUsername || "-"}
                </Grid>
                <Grid item xs={2}>
                  {m.mnc ? "Yes" : "No"}
                </Grid>
                <Grid item xs={1}>
                  <IconButton
                    aria-label="delete module"
                    color="error"
                    onClick={() => handleDelete(m.code)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </Grid>
              </Grid>
            );
          })}
        </>
      )}
      
      <AverageGrade />
      <GetModuleByCode />
      
      <br />
      <br />

      <AddModule
        update={updateModules}
        onError={setError}
        onSuccess={setSuccess}
      />
    </App>
  );
}

export default Modules;