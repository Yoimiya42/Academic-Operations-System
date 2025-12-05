import { createSlice } from "@reduxjs/toolkit";
import { loginApi } from "@/api/authApi";
import { 
  setToken as _setToken,
  setRole as _setRole,
  getToken,
  getRole,
  removeToken
} from "@/utils/token";

const userStore = createSlice({
  name: "user",
  initialState: {
    token: getToken() || null,
    role: getRole() || null,
    userInfo: {}
  },

  reducers: {
    setToken(state, action) {
      state.token = action.payload;
      _setToken(action.payload);
    },

    setRole(state, action) {
      state.role = action.payload;
      _setRole(action.payload);
    },

    setUserInfo(state, action) {
      state.userInfo = action.payload;
    },

    clearUser(state) {
      state.token = null;
      state.role = null;
      state.userInfo = {};
      removeToken();
    }
  }
});

export const { setToken, setRole, setUserInfo, clearUser } = userStore.actions;
export default userStore.reducer;


