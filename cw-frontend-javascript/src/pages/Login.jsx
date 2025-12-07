import React, { useState } from "react";
import { useDispatch } from "react-redux";
import { fetchLogin } from "@/store/modules/user";
import { useNavigate } from "react-router-dom";

import {
  Card,
  TextField,
  Button,
  Typography,
  Box,
  Alert
} from "@mui/material";

const Login = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();

  // Form fields
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [errorMsg, setErrorMsg] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMsg("");

    try {
      // dispatch → fetchLogin → loginApi → backend
      const role = await dispatch(fetchLogin({ username, password }));
      console.log("Logged in with role:", role);
      // Redirect based on role
      if (role === "ROLE_ADMIN") navigate("/home");
      else if (role === "ROLE_TEACHER") navigate("/teacherdashboard");
      else if (role === "ROLE_STUDENT") navigate("/studentdashboard");
      else navigate("/");

    } catch (err) {
      console.error(err);
      setErrorMsg("Invalid username or password.");
    }
  };

  return (
    <Box
      sx={{
        display: "flex",
        justifyContent: "center",
        marginTop: 12
      }}
    >
      <Card sx={{ padding: 4, width: 360 }}>

        <Typography variant="h5" textAlign="center" marginBottom={3}>
          Login
        </Typography>

        {errorMsg && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {errorMsg}
          </Alert>
        )}

        <form onSubmit={handleSubmit}>
          <TextField
            label="Username"
            variant="outlined"
            fullWidth
            margin="normal"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />

          <TextField
            label="Password"
            type="password"
            variant="outlined"
            fullWidth
            margin="normal"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />

          <Button
            variant="contained"
            fullWidth
            type="submit"
            sx={{ mt: 2 }}
          >
            Login
          </Button>
        </form>
      </Card>
    </Box>
  );
};

export default Login;
