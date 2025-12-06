import { useSelector } from "react-redux";
import { Navigate } from "react-router-dom";

// new parameter allowedRoles: an array like ["ADMIN"] or ["STUDENT", "TEACHER"]
const AuthRoute = ({ children, allowedRoles }) => {
  const token = useSelector((state) => state.user.token);
  
  // Read role from Redux first. If Redux is empty after a page refresh,
  // fallback to localStorage to avoid incorrect role detection.
  const userRole = useSelector((state) => state.user.role) || localStorage.getItem("role");

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && allowedRoles.length > 0) {
    if (!allowedRoles.includes(userRole)) {
      return <Navigate to="/login" replace />;
    }
  }

  return children;
};

export default AuthRoute;
