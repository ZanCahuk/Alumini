import axios from "axios"

const api = axios.create({
    baseURL: process.env.REACT_APP_BASE_URL,
    timeout: 30000,
})


export const slikaUrl = (id) =>
  `${api.defaults.baseURL ?? ""}/slike/prejmi/${id}`;


api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export default api;
