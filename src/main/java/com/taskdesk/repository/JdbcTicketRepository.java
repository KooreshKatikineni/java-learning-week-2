
package com.taskdesk.repository;

import com.taskdesk.config.DBConnection;
import com.taskdesk.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
                (id, title, description, status, priority)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ticket.getId());
            statement.setString(2, ticket.getTitle());
            statement.setString(3, ticket.getDescription());
            statement.setString(4, ticket.getStatus());
            statement.setString(5, ticket.getPriority());

            statement.executeUpdate();
        }
    }

    // READ: Get all tickets
    @Override
    public List<Ticket> findAll() throws SQLException {

        String sql = "SELECT * FROM tickets ORDER BY id";
        List<Ticket> tickets = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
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

        String sql = "SELECT * FROM tickets WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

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
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setInt(2, id);

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE: Delete a ticket
    @Override
    public boolean deleteById(int id) throws SQLException {

        String sql = "DELETE FROM tickets WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database row into a Ticket object
    private Ticket mapRowToTicket(ResultSet resultSet)
            throws SQLException {

        Timestamp timestamp = resultSet.getTimestamp("created_at");

        return new Ticket(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("status"),
                resultSet.getString("priority"),
                timestamp != null ? timestamp.toLocalDateTime() : null,
                null
        );
    }
}
