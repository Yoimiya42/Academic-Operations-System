// src/api/loginRequest.js
import axios from "axios";
import { getToken, removeToken } from "@/utils/token";
import { API_ENDPOINT } from "../config";


const loginRequest = axios.create(
  {
    baseURL: API_ENDPOINT,
    timeout: 5000,
  }
);



export default loginRequest;
