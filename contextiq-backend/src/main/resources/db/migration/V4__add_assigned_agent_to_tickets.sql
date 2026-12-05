ALTER TABLE tickets ADD COLUMN assigned_agent_id BIGINT REFERENCES users(id);
CREATE INDEX idx_tickets_assigned_agent_id ON tickets(assigned_agent_id);