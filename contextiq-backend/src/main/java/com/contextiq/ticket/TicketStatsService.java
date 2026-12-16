package com.contextiq.ticket;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TicketStatsService {

    private final TicketRepository ticketRepository;

    public TicketStatsService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Cacheable(value = "ticketCounts", key = "'all'")
    public Map<String, Long> counts() {
        Map<String, Long> result = new LinkedHashMap<>();
        long total = 0;
        for (TicketStatus s : TicketStatus.values()) {
            long count = ticketRepository.countByStatus(s);
            result.put(s.name(), count);
            total += count;
        }
        result.put("ALL", total);
        return result;
    }
}