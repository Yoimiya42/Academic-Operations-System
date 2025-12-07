
import axios from "axios";
import { getToken, removeToken } from "@/utils/token";
import { API_ENDPOINT } from "../config";


const request = axios.create(
  {
    baseURL: API_ENDPOINT,
    timeout: 5000,
  }
);


// Request interceptor to add token to headers
request.interceptors.request.use(
  (config) => {
    if (!config.url.includes("/auth/login")) {
      const token = getToken();
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor to handle errors globally
request.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    if (error.response?.status === 401) {
      removeToken();
      window.location.href = "/login";  
    }
    return Promise.reject(error);
  }
);  

export default request;