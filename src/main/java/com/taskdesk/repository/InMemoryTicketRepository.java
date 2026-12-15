
package com.taskdesk.repository;

import com.taskdesk.model.Ticket;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTicketRepository implements TicketRepository {

    private final Map<Integer, Ticket> tickets = new HashMap<>();

    @Override
    public void save(Ticket ticket) throws SQLException {
        tickets.put(ticket.getId(), ticket);
    }

    @Override
    public List<Ticket> findAll() throws SQLException {
        return new ArrayList<>(tickets.values());
    }

    @Override
    public Optional<Ticket> findById(int id) throws SQLException {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public boolean updateStatus(int id, String newStatus)
            throws SQLException {

        Ticket ticket = tickets.get(id);

        if (ticket == null) {
            return false;
        }

        ticket.setStatus(newStatus);
        return true;
    }

    @Override
    public boolean deleteById(int id) throws SQLException {
        return tickets.remove(id) != null;
    }
}
