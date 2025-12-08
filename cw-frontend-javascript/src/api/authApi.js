
import  loginRequest  from "./loginRequest";

/**
 * Login API
 * Calls backend POST /auth/login
 * 
 * Backend returns:
 * {
 *   code: 200,
 *   msg: "success",
 *   data: {
 *      token: "...",
 *      role: "ADMIN" | "TEACHER" | "STUDENT"
 *   }
 * }
 */
export function loginApi({ username, password }) {
  return loginRequest.post("/auth/login", {
    username,
    password,
  });
}
