import api from "./axiosInstance";

export const getAgentTickets = (params) =>
  api.get("/api/agent/tickets", { params }).then((r) => r.data);

export const getAgentTicket = (id) =>
  api.get(`/api/agent/tickets/${id}`).then((r) => r.data);

export const assignToMe = (id) =>
  api.post(`/api/agent/tickets/${id}/assign-to-me`).then((r) => r.data);

export const updateStatus = (id, status) =>
  api.patch(`/api/agent/tickets/${id}/status`, { status }).then((r) => r.data);

export const getAgentReplies = (id) =>
  api.get(`/api/agent/tickets/${id}/replies`).then((r) => r.data);

export const addAgentReply = (id, body) =>
  api.post(`/api/agent/tickets/${id}/replies`, { body }).then((r) => r.data);

export const analyzeTicket = (id) =>
  api.post(`/api/agent/tickets/${id}/analyze`).then((r) => r.data);

export const getTicketCounts = () =>
  api.get("/api/agent/ticket-counts").then((r) => r.data);