package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Read-only tools the AI may call. No tool writes anything. */
@Service
public class AgentToolService {

    private static final Logger log = LoggerFactory.getLogger(AgentToolService.class);

    private final JdbcTemplate jdbc;
    private final ReplySuggestionService suggestionService;

    public AgentToolService(JdbcTemplate jdbc, ReplySuggestionService suggestionService) {
        this.jdbc = jdbc;
        this.suggestionService = suggestionService;
    }

    /** Tool list that is sent to Gemini. */
    public List<Map<String, Object>> declarations() {
        return List.of(
                tool("get_ticket",
                        "Get one support ticket: status, priority, subject, description, summary, customer, agent.",
                        "ticketId", "INTEGER"),
                tool("get_customer_history",
                        "Get the 5 most recent tickets of one customer (by customer id).",
                        "customerId", "INTEGER"),
                tool("search_knowledge",
                        "Search the company policy documents. Returns the best matching snippets.",
                        "query", "STRING"));
    }

    /** Runs one tool. Checks the role first, then logs the call. */
    public Map<String, Object> execute(String name, Map<String, Object> args) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        requireAgent(auth);
        String who = auth.getName();
        log.info("AI TOOL CALL user={} tool={} args={}", who, name, args);

        try {
            return switch (name) {
                case "get_ticket" -> getTicket(number(args, "ticketId"));
                case "get_customer_history" -> getHistory(number(args, "customerId"));
                case "search_knowledge" -> searchKnowledge(String.valueOf(args.get("query")));
                default -> Map.of("error", "Unknown tool");
            };
        } catch (AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            log.warn("AI tool {} failed: {}", name, e.getMessage());
            return Map.of("error", "Tool failed: bad input or no data");
        }
    }

    // ---------- tools ----------

    private Map<String, Object> getTicket(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT t.id, t.subject, t.description, t.status, t.priority, t.category,
                       t.summary, t.sentiment, t.created_at, t.customer_id,
                       c.full_name AS customer_name, a.full_name AS agent_name
                FROM tickets t
                JOIN users c ON c.id = t.customer_id
                LEFT JOIN users a ON a.id = t.assigned_agent_id
                WHERE t.id = ?
                """, id);
        if (rows.isEmpty()) {
            return Map.of("error", "Ticket not found");
        }
        return Map.of("data", safe(rows.get(0), 1500));
    }

    private Map<String, Object> getHistory(long customerId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT id, subject, status, priority, created_at
                FROM tickets WHERE customer_id = ?
                ORDER BY created_at DESC LIMIT 5
                """, customerId);
        return Map.of("data", rows.stream().map(r -> safe(r, 200)).toList());
    }

    private Map<String, Object> searchKnowledge(String query) {
        var chunks = suggestionService.findChunks(PromptGuard.sanitize(query));
        return Map.of("data", chunks.stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("document", c.documentTitle());
            m.put("chunkIndex", c.chunkIndex());
            m.put("score", c.score());
            m.put("content", PromptGuard.sanitize(c.content()));
            return m;
        }).toList());
    }

    // ---------- helpers ----------

    private void requireAgent(Authentication auth) {
        boolean ok = auth != null && auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_AGENT") || a.getAuthority().equals("ROLE_ADMIN"));
        if (!ok) {
            throw new AccessDeniedException("AI tools are only for agents and admins");
        }
    }

    private long number(Map<String, Object> args, String key) {
        return ((Number) args.get(key)).longValue();
    }

    /** Cuts long text, removes hidden characters, turns dates into text. */
    private Map<String, Object> safe(Map<String, Object> row, int maxText) {
        Map<String, Object> out = new LinkedHashMap<>();
        row.forEach((k, v) -> {
            if (v instanceof String s) {
                String cut = s.length() > maxText ? s.substring(0, maxText) : s;
                out.put(k, PromptGuard.sanitize(cut));
            } else if (v == null || v instanceof Number || v instanceof Boolean) {
                out.put(k, v);
            } else {
                out.put(k, v.toString());
            }
        });
        return out;
    }

    private Map<String, Object> tool(String name, String description, String param, String type) {
        return Map.of(
                "name", name,
                "description", description,
                "parameters", Map.of(
                        "type", "OBJECT",
                        "properties", Map.of(param, Map.of("type", type)),
                        "required", List.of(param)));
    }

}