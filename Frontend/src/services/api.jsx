import axios from "axios"

const api = axios.create({
    baseURL: process.env.REACT_APP_BASE_URL,
    timeout: 30000,
})
export default api;

export const slikaUrl = (id) =>
  `${api.defaults.baseURL ?? ""}/slike/prejmi/${id}`;
