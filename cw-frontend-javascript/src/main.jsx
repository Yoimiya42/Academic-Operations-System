import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { Provider } from "react-redux";
import { createBrowserRouter, RouterProvider } from "react-router-dom";
import store from "./store";  
import RoleRoute from "./components/RoleRoute";
import { Navigate } from "react-router-dom";

import "@fontsource/roboto/300.css";
import "@fontsource/roboto/400.css";
import "@fontsource/roboto/500.css";
import "@fontsource/roboto/700.css";
import Home from "./Home";
import Modules from "./module/Modules";
import Students from "./student/Students";
import Grades from "./grade/Grades";
import Registration from "./registration/Registration";
import BatchByExcel from "./batchByExcel/BatchByExcel";
import Login from "./pages/Login";

import StudentDashboard from "./pages/StudentDashboard.jsx";
import TeacherDashboard from "./pages/TeacherDashboard.jsx";

const router = createBrowserRouter([
  { path: "/", element: <Navigate to="/login" replace /> },

  { path: "/login", element: <Login /> },

  // Admin
  {
    path: "/home",
    element: (
      <RoleRoute allowedRoles={["ADMIN"]}>
        <Home />
      </RoleRoute>
    ),
  },
  {
    path: "/modules",
    element: (
      <RoleRoute allowedRoles={["ADMIN"]}>
        <Modules />
      </RoleRoute>
    ),
  },
  {
    path: "/students",
    element: (
      <RoleRoute allowedRoles={["ADMIN"]}>
        <Students />
      </RoleRoute>
    ),
  },
  {
    path: "/grades",
    element: (
      <RoleRoute allowedRoles={["ADMIN"]}>
        <Grades />
      </RoleRoute>
    ),
  },
  {
    path: "/registration",
    element: (
      <RoleRoute allowedRoles={["ADMIN"]}>
        <Registration />
      </RoleRoute>
    ),
  },
  {
    path: "/batchByExcel",
    element: (
      <RoleRoute allowedRoles={["ADMIN"]}>
        <BatchByExcel />
      </RoleRoute>
    ),
  },

  // StudentDashboard
  {
    path: "/studentdashboard",
    element: (
      <RoleRoute allowedRoles={["STUDENT"]}>
        <StudentDashboard />
      </RoleRoute>
    ),
  },
  // DUMMYTeacherDashboard
    {
      path: "/teacherdashboard",
      element: (
        <RoleRoute allowedRoles={["TEACHER"]}>
          <TeacherDashboard />
        </RoleRoute>
      ),
    },
]);

createRoot(document.getElementById("root")).render(
  <StrictMode>
    <Provider store={store}>       
      <RouterProvider router={router} />
    </Provider>
  </StrictMode>,
);
