import api from "./axiosInstance";

// Gets a fresh CSRF cookie from the backend
const fetchCsrf = () => api.get("/api/auth/csrf");

export async function registerUser(data) {
  await fetchCsrf();
  const res = await api.post("/api/auth/register", data);
  return res.data;
}

export async function loginUser(email, password) {
  await fetchCsrf();
  const res = await api.post("/api/auth/login", { email, password });
  return res.data;
}

export async function logoutUser() {
  await fetchCsrf();
  await api.post("/api/auth/logout");
}

export async function getMe() {
  const res = await api.get("/api/auth/me");
  return res.data;
}