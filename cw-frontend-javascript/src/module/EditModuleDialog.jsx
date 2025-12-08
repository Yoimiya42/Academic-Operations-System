import React from "react";
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Switch,
  FormControlLabel,
  Button,
  Stack
} from "@mui/material";
import request from "../api/request";
import { API } from "../api/endpoints";

export default function EditModuleDialog({ open, module, onClose, onSuccess, onError, refresh }) {

  if (!module) return null;

  // Editable fields（不能改 teacherUsername）
  const [name, setName] = React.useState(module.name);
  const [mnc, setMnc] = React.useState(module.mnc);

  function handleSave() {
    const payload = {
      name,
      mnc,
      teacherUsername: module.teacherUsername  // 重要：保持不变
    };

    request.put(`${API.ADMIN.SDR_MODULES}/${module.code}`, payload)
      .then(() => {
        onSuccess(`Module ${module.code} updated successfully.`);
        refresh();
        onClose();
      })
      .catch((error) => {
        const msg = error.response?.data?.message || error.message;
        onError(`Update failed: ${msg}`);
      });
  }

  return (
    <Dialog open={open} onClose={onClose} fullWidth>
      <DialogTitle>Edit Module – {module.code}</DialogTitle>

      <DialogContent>
        <Stack spacing={2}>
          <TextField
            label="Module Code"
            value={module.code}
            disabled
          />

          <TextField
            label="Teacher Username"
            value={module.teacherUsername}
            disabled
          />

          <TextField
            label="Module Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />

          <FormControlLabel
            control={
              <Switch checked={mnc} onChange={(e) => setMnc(e.target.checked)} />
            }
            label="MNC?"
          />
        </Stack>
      </DialogContent>

      <DialogActions>
        <Button onClick={onClose}>Cancel</Button>
        <Button variant="contained" onClick={handleSave}>Save</Button>
      </DialogActions>
    </Dialog>
  );
}
