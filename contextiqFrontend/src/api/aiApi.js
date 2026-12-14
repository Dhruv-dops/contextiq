import api from "./axiosInstance";

export async function askAssistant(message, ticketId) {
  return (await api.post("/api/agent/assistant", { message, ticketId })).data;
}

export async function searchKnowledge(query, limit = 5) {
  return (await api.post("/api/admin/knowledge/search", { query, limit })).data;
}

// URL for the live stream (opened with EventSource)
export function streamUrl(id) {
  return `http://localhost:8080/api/agent/tickets/${id}/suggest-reply/stream`;
}