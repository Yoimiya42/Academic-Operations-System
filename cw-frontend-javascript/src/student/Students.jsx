import React from "react";
import axios from "axios";
// 1. 从 @mui/material 导入 Grid (v1) 和其他所需组件
import {
  Breadcrumbs,
  Link,
  Typography,
  Alert,
  Grid, // 1a. 确保这是 Grid v1
  IconButton, // 1b. 为删除按钮导入
  Collapse, // 1c. 为提示信息导入
} from "@mui/material";
import DeleteIcon from "@mui/icons-material/Delete"; // 1d. 导入删除图标
import App from "../App";
import { API_ENDPOINT } from "../config";
import AddStudent from "./AddStudent";
import GetStudentById from "./GetStudentById"; // 2. 导入 GetStudentById 组件

function Students() {
  const [students, setStudents] = React.useState([]);
  const [error, setError] = React.useState();
  const [success, setSuccess] = React.useState(); // 3. 添加 success 状态

  React.useEffect(() => {
    updateStudents();
  }, []);

  function updateStudents() {
    axios
      .get(`${API_ENDPOINT}/students`)
      .then((response) => {
        // 确保 Spring Data REST 结构存在
        if (response.data && response.data._embedded) {
          setStudents(response.data._embedded.students);
        } else {
          setStudents([]); // 如果没有 _embedded 结构，则设置为空
        }
      })
      .catch((response) => {
        setError(response.message);
        setStudents([]); // 出错时也清空列表
      });
  }

  /**
   * 4. 添加删除学生的函数 (deleteStudent 功能)
   * @param {number} id 要删除的学生 ID
   */
  function handleDelete(id) {
    setError(null); // 清除旧错误
    setSuccess(null); // 清除旧成功信息

    axios
      .delete(`${API_ENDPOINT}/students/${id}`)
      .then(() => {
        setSuccess(`Student ${id} deleted successfully.`);
        updateStudents(); // 删除成功后刷新列表
      })
      .catch((response) => {
        setError(response.message);
      });
  }

  // 5. 添加辅助函数来关闭提示
  const closeError = () => setError(null);
  const closeSuccess = () => setSuccess(null);

  return (
    <App>
      <Breadcrumbs sx={{ marginBottom: "30px" }}>
        <Link underline="hover" color="inherit" href="/">
          Home
        </Link>
        <Typography sx={{ color: "text.primary" }}>Students</Typography>
      </Breadcrumbs>

      {/* 6. 添加可关闭的提示信息 */}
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

      {!error && students.length < 1 && (
        <Alert color="warning">No students</Alert>
      )}
      {students.length > 0 && (
        <>
          {/* 7. 修改列表标题，增加 "Actions" 列 */}
          <Grid container style={{ padding: "10px 0", fontWeight: "bold", borderBottom: "2px solid black" }}>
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
            <Grid item xs={3}> {/* 宽度从 4 改为 3 */}
              email
            </Grid>
            <Grid item xs={1}> {/* 新增 "Actions" 列 */}
              Actions
            </Grid>
          </Grid>
          {/* 8. 渲染学生列表，增加删除按钮 */}
          {students.map((s) => {
            return (
              <Grid
                container
                key={s.id}
                style={{
                  padding: "10px 0",
                  borderBottom: "1px solid #eee",
                  alignItems: "center", // 让按钮垂直居中
                }}
              >
                <Grid item xs={2}>
                  {s.id}
                </Grid>
                <Grid item xs={2}>
                  {s.firstName}
                </Grid>
                <Grid item xs={2}>
                  {s.lastName}
                </Grid>
                <Grid item xs={2}>
                  {s.userName}
                </Grid>
                <Grid item xs={3}> {/* 宽度从 4 改为 3 */}
                  {s.email}
                </Grid>
                <Grid item xs={1}> {/* 新增删除按钮 */}
                  <IconButton
                    aria-label="delete student"
                    color="error"
                    onClick={() => handleDelete(s.id)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </Grid>
              </Grid>
            );
          })}
        </>
      )}
      <br />
      
      {/* 9. 添加 GetStudentById 组件 (getStudentById 功能) */}
      <GetStudentById />

      <br />
      {/* 10. 修改 AddStudent，传递提示处理器 */}
      <AddStudent
        update={updateStudents}
        onError={setError}
        onSuccess={setSuccess}
      />
    </App>
  );
}

export default Students;