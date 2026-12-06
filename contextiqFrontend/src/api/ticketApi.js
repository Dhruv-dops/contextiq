import api from "./axiosInstance";

export const getMyTickets = () =>
  api.get("/api/tickets").then((r) => r.data);

export const createTicket = (data) =>
  api.post("/api/tickets", data).then((r) => r.data);

export const getTicket = (id) =>
  api.get(`/api/tickets/${id}`).then((r) => r.data);

export const getReplies = (id) =>
  api.get(`/api/tickets/${id}/replies`).then((r) => r.data);

export const addReply = (id, body) =>
  api.post(`/api/tickets/${id}/replies`, { body }).then((r) => r.data);