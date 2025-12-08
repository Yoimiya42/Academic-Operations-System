import React from "react";
import request from "../api/request";

import {
  Breadcrumbs,
  Link,
  Typography,
  Alert,
  Grid,
  IconButton,
  Collapse,
  Tooltip,
  Stack
} from "@mui/material";

import DeleteIcon from "@mui/icons-material/Delete";
import EmailIcon from "@mui/icons-material/Email";
import EditIcon from "@mui/icons-material/Edit";

import App from "../App";
import { API } from "../api/endpoints";
import { API_ENDPOINT } from "../config";

import AddStudent from "./AddStudent";
import GetStudentById from "./GetStudentById";
import AverageGrade from "./AverageGrade";
import EditStudentDialog from "./EditStudentDialog";

function Students() {
  const [students, setStudents] = React.useState([]);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState();

  // Edit dialog states
  const [editOpen, setEditOpen] = React.useState(false);
  const [selectedId, setSelectedId] = React.useState(null);

  React.useEffect(() => {
    updateStudents();
  }, []);

  function updateStudents() {
    request
      .get(`${API.ADMIN.SDR_STUDENTS}`)
      .then((response) => {
        if (response.data && response.data._embedded) {
          setStudents(response.data._embedded.students);
        } else {
          setStudents([]);
        }
      })
      .catch((response) => {
        setError(response.message);
        setStudents([]);
      });
  }

  /** DELETE student */
  function handleDelete(id) {
    setError(null);
    setSuccess(null);

    request
      .delete(`${API.ADMIN.SDR_STUDENTS}/${id}`)
      .then(() => {
        setSuccess(`Student ${id} deleted successfully.`);
        updateStudents();
      })
      .catch((response) => {
        setError(response.message);
      });
  }

  /** EMAIL student average grade */
  function handleSendEmail(id) {
    setError(null);
    setSuccess(null);

    request
      .post(`${API.ADMIN.EMAIL_STUDENT_AVG(id)}`)
      .then((response) => {
        const { averageGrade } = response.data;
        setSuccess(
          `Success! Average grade (${averageGrade}) calculated and email sent to Student ${id}.`
        );
      })
      .catch((error) => {
        if (error.response && error.response.data) {
          setError(`Failed: ${error.response.data}`);
        } else {
          setError(`Failed to send email: ${error.message}`);
        }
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
        <Typography sx={{ color: "text.primary" }}>Students</Typography>
      </Breadcrumbs>

      {/* Errors & Success */}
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

      {/* Student List */}
      {!error && students.length < 1 && (
        <Alert color="warning">No students</Alert>
      )}

      {students.length > 0 && (
        <>
          <Grid
            container
            style={{
              padding: "10px 0",
              fontWeight: "bold",
              borderBottom: "2px solid black"
            }}
          >
            <Grid item xs={2}>
              Student ID
            </Grid>
            <Grid item xs={2}>
              First Name
            </Grid>
            <Grid item xs={2}>
              Last Name
            </Grid>
            <Grid item xs={2}>
              Username
            </Grid>
            <Grid item xs={2}>
              Email
            </Grid>
            <Grid item xs={2}>
              Actions
            </Grid>
          </Grid>

          {students.map((s) => {
            return (
              <Grid
                container
                key={s.id}
                style={{
                  padding: "10px 0",
                  borderBottom: "1px solid #eee",
                  alignItems: "center"
                }}
              >
                <Grid item xs={2}>{s.id}</Grid>
                <Grid item xs={2}>{s.firstName}</Grid>
                <Grid item xs={2}>{s.lastName}</Grid>
                <Grid item xs={2}>{s.userName}</Grid>
                <Grid item xs={2}>{s.email}</Grid>

                <Grid item xs={2}>
                  {/* EDIT BUTTON */}
                  <Tooltip title="Edit Student">
                    <IconButton
                      color="primary"
                      onClick={() => {
                        setSelectedId(s.id);
                        setEditOpen(true);
                      }}
                    >
                      <EditIcon />
                    </IconButton>
                  </Tooltip>

                  {/* DELETE BUTTON */}
                  <Tooltip title="Delete Student">
                    <IconButton
                      aria-label="delete student"
                      color="error"
                      onClick={() => handleDelete(s.id)}
                    >
                      <DeleteIcon />
                    </IconButton>
                  </Tooltip>

                  {/* SEND EMAIL */}
                  <Tooltip title="Compute Average & Send Email">
                    <IconButton
                      aria-label="send email"
                      color="secondary"
                      onClick={() => handleSendEmail(s.id)}
                      sx={{ marginLeft: 1 }}
                    >
                      <EmailIcon />
                    </IconButton>
                  </Tooltip>
                </Grid>
              </Grid>
            );
          })}
        </>
      )}

      <br />

      {/* Other Components */}
      <AverageGrade />
      <GetStudentById />

      <br />
      <AddStudent update={updateStudents} onError={setError} onSuccess={setSuccess} />

      {/* EDIT DIALOG */}
      <EditStudentDialog
        open={editOpen}
        studentId={selectedId}
        onClose={() => setEditOpen(false)}
        onUpdated={updateStudents}
      />
    </App>
  );
}

export default Students;
