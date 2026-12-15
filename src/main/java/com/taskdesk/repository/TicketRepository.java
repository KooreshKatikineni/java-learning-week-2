
package com.taskdesk.repository;

import com.taskdesk.model.Ticket;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    void save(Ticket ticket) throws SQLException;

    List<Ticket> findAll() throws SQLException;

    Optional<Ticket> findById(int id) throws SQLException;

    boolean updateStatus(int id, String newStatus)
            throws SQLException;

    boolean deleteById(int id) throws SQLException;
}
