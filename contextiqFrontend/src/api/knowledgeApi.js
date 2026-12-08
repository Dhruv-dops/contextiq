import api from "./axiosInstance";

export const getDocuments = () =>
  api.get("/api/admin/knowledge").then((r) => r.data);

export const uploadDocument = (file, title) => {
  const form = new FormData();
  form.append("file", file);
  if (title) form.append("title", title);
  return api.post("/api/admin/knowledge", form).then((r) => r.data);
};

export const getChunks = (id) =>
  api.get(`/api/admin/knowledge/${id}/chunks`).then((r) => r.data);

export const deleteDocument = (id) =>
  api.delete(`/api/admin/knowledge/${id}`);