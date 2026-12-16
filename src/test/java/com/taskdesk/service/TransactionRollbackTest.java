
package com.taskdesk.service;

import com.taskdesk.config.DBConnection;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class TransactionRollbackTest {

    @Test
    void shouldRollbackAssignmentWhenCommentInsertionFails()
            throws SQLException {

        int agentId = 1900000001;
        int ticketId = 1900000002;

        TicketManager ticketManager = new TicketManager();

        try {
            // Prepare test data in PostgreSQL
            try (Connection connection = DBConnection.getConnection()) {

                try (PreparedStatement statement =
                             connection.prepareStatement("""
                                     INSERT INTO agents (id, name, email)
                                     VALUES (?, ?, ?)
                                     """)) {

                    statement.setInt(1, agentId);
                    statement.setString(2, "Rollback Test Agent");
                    statement.setString(3, "rollback-test@example.com");
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement("""
                                     INSERT INTO tickets
                                     (id, title, description, status,
                                      priority, assigned_agent_id)
                                     VALUES (?, ?, ?, ?, ?, NULL)
                                     """)) {

                    statement.setInt(1, ticketId);
                    statement.setString(2, "Rollback Test Ticket");
                    statement.setString(3, "Testing transaction rollback");
                    statement.setString(4, "OPEN");
                    statement.setString(5, "HIGH");
                    statement.executeUpdate();
                }
            }

            // Assignment succeeds, but comment insertion should fail.
            assertThrows(RuntimeException.class, () ->
                    ticketManager.assignAndComment(
                            ticketId,
                            agentId,
                            null
                    )
            );

            // Verify the ticket assignment was rolled back.
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement("""
                                 SELECT assigned_agent_id
                                 FROM tickets
                                 WHERE id = ?
                                 """)) {

                statement.setInt(1, ticketId);

                try (ResultSet resultSet = statement.executeQuery()) {

                    assertTrue(resultSet.next());

                    Integer assignedAgentId =
                            (Integer) resultSet.getObject("assigned_agent_id");

                    assertNull(assignedAgentId,
                            "Agent assignment should have been rolled back");
                }
            }

            // Verify that no comment was inserted.
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement("""
                                 SELECT COUNT(*)
                                 FROM comments
                                 WHERE ticket_id = ?
                                 """)) {

                statement.setInt(1, ticketId);

                try (ResultSet resultSet = statement.executeQuery()) {

                    assertTrue(resultSet.next());

                    assertEquals(0, resultSet.getInt(1),
                            "No comment should exist after rollback");
                }
            }

        } finally {

            // Clean up test data
            try (Connection connection = DBConnection.getConnection()) {

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM tickets WHERE id = ?")) {
                    statement.setInt(1, ticketId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "DELETE FROM agents WHERE id = ?")) {
                    statement.setInt(1, agentId);
                    statement.executeUpdate();
                }
            }
        }
    }
}
