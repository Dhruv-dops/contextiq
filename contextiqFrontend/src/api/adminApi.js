import api from "./axiosInstance";

export const getDashboard = () =>
  api.get("/api/admin/dashboard").then((r) => r.data);

export const getUsers = (params) =>
  api.get("/api/admin/users", { params }).then((r) => r.data);

export const changeRole = (id, role) =>
  api.patch(`/api/admin/users/${id}/role`, { role }).then((r) => r.data);

export const setUserEnabled = (id, enabled) =>
  api.patch(`/api/admin/users/${id}/enabled`, { enabled }).then((r) => r.data);

export const getAuditLogs = (params) =>
  api.get("/api/admin/audit-logs", { params }).then((r) => r.data);