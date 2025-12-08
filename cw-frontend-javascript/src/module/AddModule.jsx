import React from "react";
import request from "../api/request";
import {
  Paper,
  TextField,
  Switch,
  FormControlLabel,
  Button,
  Typography,
  Alert,
  Collapse,
  Stack
} from "@mui/material";
import { API } from "../api/endpoints";

function AddModule({ update, onError, onSuccess }) {

  const emptyModule = {
    code: "",
    name: "",
    mnc: false,
    teacherUsername: ""
  };

  const [module, setModule] = React.useState(emptyModule);
  const [formError, setFormError] = React.useState(null);

  function handleChange(e) {
    const { name, value, checked, type } = e.target;
    if (type === "checkbox") {
      setModule({ ...module, [name]: checked });
    } else if (name === "code") {
      setModule({ ...module, [name]: value.toUpperCase() });
    } else {
      setModule({ ...module, [name]: value });
    }
  }

  function validateForm() {
    if (!module.code || !module.name || !module.teacherUsername) {
      setFormError("Module Code, Name, Teacher Username are required.");
      return false;
    }
    setFormError(null);
    return true;
  }

  function addRequest() {
    if (!validateForm()) return;

    onError?.(null);
    onSuccess?.(null);

    request.post(`${API.ADMIN.SDR_MODULES}`, module)
      .then(() => {
        onSuccess(`Module ${module.code} added successfully.`);
        update();
        setModule(emptyModule);
      })
      .catch((err) => {
        const msg = err.response?.data?.message || err.message;
        onError(`ADD Error: ${msg}`);
      });
  }

  return (
    <Paper sx={{ padding: "30px" }}>
      <Typography variant="h5">Add Module</Typography>

      <br />

      <TextField
        label="Module Code"
        name="code"
        value={module.code}
        onChange={handleChange}
        helperText="Required. Uppercase enforced."
      />

      <TextField
        label="Module Name"
        name="name"
        value={module.name}
        onChange={handleChange}
      />

      <TextField
        label="Teacher Username"
        name="teacherUsername"
        value={module.teacherUsername}
        onChange={handleChange}
        helperText="A login account will be created with this username."
      />

      <FormControlLabel
        control={
          <Switch
            name="mnc"
            checked={module.mnc}
            onChange={handleChange}
          />
        }
        label="MNC?"
      />

      <br /><br />

      <Stack direction="row" spacing={2}>
        <Button onClick={addRequest} variant="contained" color="primary">
          Add Module
        </Button>
      </Stack>

      <Collapse in={!!formError}>
        <Alert severity="warning" onClose={() => setFormError(null)}>
          {formError}
        </Alert>
      </Collapse>
    </Paper>
  );
}

export default AddModule;
