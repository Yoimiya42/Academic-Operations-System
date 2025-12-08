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
  Stack, 
} from "@mui/material";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";


function AddModule(props) {
  const emptyModule = {
    code: "",
    name: "",
    mnc: false,
    teacherUsername: ""
  };

  const [module, setModule] = React.useState(emptyModule);
  const [formError, setFormError] = React.useState();

  const isUpdate = Boolean(module.code);
 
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
      setFormError("Module Code, Module Name and Teacher Username are required.");
      return false;
    }
    setFormError(null);
    return true;
  }

  /**
   * Add Post.
   */
  function addRequest() {
    if (props.onError) props.onError(null);
    if (props.onSuccess) props.onSuccess(null);

    if (!validateForm()) return; 

    request
      .post(`${API.ADMIN.SDR_MODULES}`, module)
      .then(() => {
        props.onSuccess(`Module ${module.code} added successfully!`);
        props.update();
        setModule(emptyModule); 
      })
      .catch((error) => {
        const errorData = error.response?.data;
        const errorMessage = errorData?.message || JSON.stringify(errorData) || "(Check if Module Code already exists)";

        props.onError(
          `ADD Error: ${error.message} - ${errorMessage}`
        );
      });
  }

  /**
   * Add Update function.
   */
  function updateRequest() {
    if (props.onError) props.onError(null);
    if (props.onSuccess) props.onSuccess(null);

    if (!validateForm()) return;

    request
      .put(`${API.ADMIN.SDR_MODULES}/${module.code}`, module)
      .then(() => {
        props.onSuccess(`Module ${module.code} updated successfully!`);
        props.update();
        setModule(emptyModule);
      })
      .catch((error) => {
        const errorData = error.response?.data;
        const errorMessage = errorData?.message || JSON.stringify(errorData) || "(Check if Module Code already exists)";

        props.onError(
          `ADD Error: ${error.message} - ${errorMessage}`
        );
      });
  }

  return (
    <Paper sx={{ padding: "30px" }}>
      <Typography variant="h5">Manage Module</Typography>
      <br />
      <TextField
        label="Teacher Username"
        name="teacherUsername"
        value={module.teacherUsername}
        onChange={handleChange}
        disabled={isUpdate}  
        helperText={
          isUpdate 
          ? "Username cannot be changed after creation." 
          : "Once created, it cannot be modified. We will generate a teacher account with the same username for them to log in."
        }
      />
      <TextField
        label="Module Code"
        name="code"
        value={module.code}
        onChange={handleChange}
        helperText="Required for Add and Update. Will be UPPERCASE."
        error={formError && !module.code}
      />
      <TextField
        label="Module Name"
        name="name"
        value={module.name}
        onChange={handleChange}
        helperText="Required."
        error={formError && !module.name}
      />
      <br />
      <FormControlLabel
        control={
          <Switch
            name="mnc"
            checked={module.mnc}
            onChange={handleChange}
            id="is_mnc"
          />
        }
        label="MNC?"
      />
      <br />
      <br />
      <Stack direction="row" spacing={2}>
        <Button onClick={addRequest} variant="contained" color="primary">
          Add New Module
        </Button>
        <Button onClick={updateRequest} variant="contained" color="secondary">
          Update Existing Module
        </Button>
      </Stack>
      <br />
      <br />
      <Collapse in={!!formError}>
        <Alert severity="warning" onClose={() => setFormError(null)}>
          {formError}
        </Alert>
      </Collapse>
    </Paper>
  );
}

export default AddModule;