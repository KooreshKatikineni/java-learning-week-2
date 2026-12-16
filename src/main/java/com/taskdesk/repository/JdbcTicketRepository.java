
package com.taskdesk.repository;

import com.taskdesk.config.DBConnection;
import com.taskdesk.model.Agent;
import com.taskdesk.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTicketRepository implements TicketRepository {

    // CREATE: Save a ticket
    @Override
    public void save(Ticket ticket) throws SQLException {

        String sql = """
                INSERT INTO tickets
                (id, title, description, status, priority, assigned_agent_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, ticket.getId());
            statement.setString(2, ticket.getTitle());
            statement.setString(3, ticket.getDescription());
            statement.setString(4, ticket.getStatus());
            statement.setString(5, ticket.getPriority());

            if (ticket.getAssignedAgent() != null) {
                statement.setInt(6, ticket.getAssignedAgent().getId());
            } else {
                statement.setNull(6, Types.INTEGER);
            }

            statement.executeUpdate();
        }
    }

    // READ: Get all tickets with assigned agent details
    @Override
    public List<Ticket> findAll() throws SQLException {

        String sql = """
                SELECT
                    t.id,
                    t.title,
                    t.description,
                    t.status,
                    t.priority,
                    t.created_at,
                    a.id AS agent_id,
                    a.name AS agent_name,
                    a.email AS agent_email
                FROM tickets t
                LEFT JOIN agents a
                    ON t.assigned_agent_id = a.id
                ORDER BY t.id
                """;

        List<Ticket> tickets = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tickets.add(mapRowToTicket(resultSet));
            }
        }

        return tickets;
    }

    // READ: Get one ticket by ID
    @Override
    public Optional<Ticket> findById(int id) throws SQLException {

        String sql = """
                SELECT
                    t.id,
                    t.title,
                    t.description,
                    t.status,
                    t.priority,
                    t.created_at,
                    a.id AS agent_id,
                    a.name AS agent_name,
                    a.email AS agent_email
                FROM tickets t
                LEFT JOIN agents a
                    ON t.assigned_agent_id = a.id
                WHERE t.id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapRowToTicket(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    // UPDATE: Change ticket status
    @Override
    public boolean updateStatus(int id, String newStatus)
            throws SQLException {

        String sql = "UPDATE tickets SET status = ? WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setInt(2, id);

            return statement.executeUpdate() > 0;
        }
    }

    // UPDATE: Assign an agent using an existing connection
    public boolean assignAgent(
            Connection connection,
            int ticketId,
            int agentId
    ) throws SQLException {

        String sql = """
                UPDATE tickets
                SET assigned_agent_id = ?
                WHERE id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, agentId);
            statement.setInt(2, ticketId);

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE: Delete a ticket
    @Override
    public boolean deleteById(int id) throws SQLException {

        String sql = "DELETE FROM tickets WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database row into a Ticket object
    private Ticket mapRowToTicket(ResultSet resultSet)
            throws SQLException {

        Timestamp timestamp = resultSet.getTimestamp("created_at");

        Agent assignedAgent = null;

        int agentId = resultSet.getInt("agent_id");

        if (!resultSet.wasNull()) {
            assignedAgent = new Agent(
                    agentId,
                    resultSet.getString("agent_name"),
                    resultSet.getString("agent_email")
            );
        }

        return new Ticket(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("status"),
                resultSet.getString("priority"),
                timestamp != null ? timestamp.toLocalDateTime() : null,
                assignedAgent
        );
    }
}
