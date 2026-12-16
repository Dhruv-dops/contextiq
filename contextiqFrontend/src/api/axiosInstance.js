import axios from "axios";

// On your computer: call the backend directly.
// On the live website: call the same address (Vercel forwards /api to Render).
const baseURL = import.meta.env.DEV ? "http://localhost:8080" : "";

const api = axios.create({
  baseURL,
  withCredentials: true,
  withXSRFToken: true,
  xsrfCookieName: "XSRF-TOKEN",
  xsrfHeaderName: "X-XSRF-TOKEN",
});

export default api;