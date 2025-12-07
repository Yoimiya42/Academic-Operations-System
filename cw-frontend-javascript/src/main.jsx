import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { Provider } from "react-redux";
import { createBrowserRouter, RouterProvider } from "react-router-dom";
import store from "./store";  
import AuthRoute from "./components/AuthRoute";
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
      <AuthRoute allowedRoles={["ADMIN"]}>
        <Home />
      </AuthRoute>
    ),
  },
  {
    path: "/modules",
    element: (
      <AuthRoute allowedRoles={["ADMIN"]}>
        <Modules />
      </AuthRoute>
    ),
  },
  {
    path: "/students",
    element: (
      <AuthRoute allowedRoles={["ADMIN"]}>
        <Students />
      </AuthRoute>
    ),
  },
  {
    path: "/grades",
    element: (
      <AuthRoute allowedRoles={["ADMIN"]}>
        <Grades />
      </AuthRoute>
    ),
  },
  {
    path: "/registration",
    element: (
      <AuthRoute allowedRoles={["ADMIN"]}>
        <Registration />
      </AuthRoute>
    ),
  },
  {
    path: "/batchByExcel",
    element: (
      <AuthRoute allowedRoles={["ADMIN"]}>
        <BatchByExcel />
      </AuthRoute>
    ),
  },

  // StudentDashboard
  {
    path: "/studentdashboard",
    element: (
      <AuthRoute allowedRoles={["STUDENT"]}>
        <StudentDashboard />
      </AuthRoute>
    ),
  },
  // DUMMYTeacherDashboard
    {
      path: "/teacherdashboard",
      element: (
        <AuthRoute allowedRoles={["TEACHER"]}>
          <TeacherDashboard />
        </AuthRoute>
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
