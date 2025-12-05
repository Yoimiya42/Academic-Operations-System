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
