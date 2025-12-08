import React from "react";
import request from "../api/request";
import {
  Breadcrumbs,
  Link,
  Typography,
  Alert,
  Grid,
  IconButton,
  Collapse
} from "@mui/material";

import DeleteIcon from "@mui/icons-material/Delete";
import EditIcon from "@mui/icons-material/Edit";

import App from "../App";
import { API } from "../api/endpoints";
import AddModule from "./AddModule";
import GetModuleByCode from "./GetModuleByCode";
import AverageGrade from "./AverageGrade";
import EditModuleDialog from "./EditModuleDialog";

function Modules() {

  const [modules, setModules] = React.useState([]);
  const [error, setError] = React.useState(null);
  const [success, setSuccess] = React.useState(null);

  // For edit dialog
  const [editOpen, setEditOpen] = React.useState(false);
  const [editModuleData, setEditModuleData] = React.useState(null);

  React.useEffect(() => {
    updateModules();
  }, []);

  function updateModules() {
    request.get(`${API.ADMIN.SDR_MODULES}`)
      .then((response) => {
        setModules(response.data?._embedded?.modules || []);
      })
      .catch((e) => {
        setError(e.message);
        setModules([]);
      });
  }

  function handleDelete(code) {
    setError(null);
    setSuccess(null);

    request.delete(`${API.ADMIN.SDR_MODULES}/${code}`)
      .then(() => {
        setSuccess(`Module ${code} deleted successfully.`);
        updateModules();
      })
      .catch((e) => setError(e.message));
  }

  function handleEdit(module) {
    setEditModuleData(module);
    setEditOpen(true);
  }

  return (
    <App>
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
        <Link underline="hover" color="inherit" href="/Home">
          Home
        </Link>
        <Typography sx={{ color: "text.primary" }}>Modules</Typography>
      </Breadcrumbs>

      <Collapse in={!!error}>
        <Alert severity="error" onClose={() => setError(null)}>{error}</Alert>
      </Collapse>

      <Collapse in={!!success}>
        <Alert severity="success" onClose={() => setSuccess(null)}>{success}</Alert>
      </Collapse>

      <Typography variant="h4" gutterBottom>
        Module List
      </Typography>

      {modules.length === 0 && !error && <Alert>No modules found</Alert>}

      {modules.length > 0 && (
        <>
          <Grid container sx={{ padding: "10px 0", fontWeight: "bold", borderBottom: "2px solid black" }}>
            <Grid item xs={2}>Code</Grid>
            <Grid item xs={4}>Name</Grid>
            <Grid item xs={3}>Teacher</Grid>
            <Grid item xs={2}>MNC</Grid>
            <Grid item xs={1}>Actions</Grid>
          </Grid>

          {modules.map((m) => (
            <Grid container key={m.code} sx={{ padding: "10px 0", borderBottom: "1px solid #eee", alignItems: "center" }}>
              <Grid item xs={2}>{m.code}</Grid>
              <Grid item xs={4}>{m.name}</Grid>
              <Grid item xs={3}>{m.teacherUsername}</Grid>
              <Grid item xs={2}>{m.mnc ? "Yes" : "No"}</Grid>

              <Grid item xs={1}>
                <IconButton color="primary" onClick={() => handleEdit(m)}>
                  <EditIcon />
                </IconButton>

                <IconButton color="error" onClick={() => handleDelete(m.code)}>
                  <DeleteIcon />
                </IconButton>
              </Grid>
            </Grid>
          ))}
        </>
      )}

      <AverageGrade />
      <GetModuleByCode />

      <br /><br />

      <AddModule update={updateModules} onError={setError} onSuccess={setSuccess} />

      {/* Edit Dialog */}
      <EditModuleDialog
        open={editOpen}
        module={editModuleData}
        onClose={() => setEditOpen(false)}
        onSuccess={setSuccess}
        onError={setError}
        refresh={updateModules}
      />
    </App>
  );
}

export default Modules;
