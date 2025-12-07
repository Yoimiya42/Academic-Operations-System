import { Container, Box, Button } from "@mui/material";
import { useDispatch } from "react-redux";
import { useNavigate } from "react-router-dom";
import { clearUser } from "./store/modules/user";
import "./App.css";

function App(props) {
const dispatch = useDispatch();
  const navigate = useNavigate();

  const handleLogout = () => {
    dispatch(clearUser());
    navigate("/login");
  };

  return (
    <Container sx={{ position: "relative" }}>
      <Box className="logout-button-wrapper">
        <Button
          variant="contained"
          color="primary"
          onClick={handleLogout}
        >
          Logout
        </Button>
      </Box>
      {props.children}
    </Container>
  );
}

export default App;
