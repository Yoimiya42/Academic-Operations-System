import { useEffect, useState } from "react";
import { request } from "@/api/request";
import {
  Box,
  Paper,
  Typography,
  Table,
  TableHead,
  TableRow,
  TableCell,
  TableBody,
} from "@mui/material";
// import TeacherGradeTable from "./TeacherGradeTable";

export default function TeacherDashboard() {
  const [modules, setModules] = useState([]);
  const [selectedModule, setSelectedModule] = useState(null);

  useEffect(() => {
    request.get("/teachers/me/modules").then((res) => {
      setModules(res.data);
    });
  }, []);

  const handleSelectModule = (moduleCode) => {
    setSelectedModule(moduleCode);
  };

  return (
    <Box sx={{ p: 4 }}>
      <Paper sx={{ p: 3, mb: 4 }}>
        <Typography variant="h5">My Modules</Typography>

        <Table sx={{ mt: 2 }}>
          <TableHead>
            <TableRow>
              <TableCell>Module Code</TableCell>
              <TableCell>Module Name</TableCell>
            </TableRow>
          </TableHead>

          <TableBody>
            {modules.map((m) => (
              <TableRow
                key={m.code}
                hover
                onClick={() => handleSelectModule(m.code)}
                sx={{ cursor: "pointer" }}
              >
                <TableCell>{m.code}</TableCell>
                <TableCell>{m.name}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Paper>

      {selectedModule && (
        <TeacherGradeTable moduleCode={selectedModule} />
      )}
    </Box>
  );
}
