import React from "react";
import { useSelector } from "react-redux";
import { Navigate, useLocation } from "react-router-dom";

export default function AuthRoute({ allowedRoles = [], children }) {
  const token = useSelector((s) => s.user.token);
  const role = useSelector((s) => s.user.role);
  const location = useLocation();

  // 1) Not authenticated
  if (!token) {
    // send to login, keep where they tried to go
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  // 2) Role check
  // If allowedRoles empty -> just requires authentication
  if (allowedRoles.length === 0 || allowedRoles.includes(role)) {
    return children;
  }

  // 3) Authenticated but not authorized
  // navigate to login or unauthorized
  return <Navigate to="/login" replace />;
}
