
import { useSelector } from "react-redux";
import { Navigate } from "react-router-dom";

const AuthRoute = ({ children }) => {
  const token = useSelector((state) => state.user.token);

  // if no token → redirect to login
  if (!token) {
    return <Navigate to="/login" replace />;
  }

  // if token → render target page
  return children;
};

export default AuthRoute;
