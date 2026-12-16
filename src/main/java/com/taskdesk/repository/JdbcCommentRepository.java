
package com.taskdesk.repository;

import com.taskdesk.config.DBConnection;
import com.taskdesk.model.Comment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JdbcCommentRepository implements CommentRepository {

    // CREATE: Save a comment using a new connection
    @Override
    public void save(Comment comment) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            save(connection, comment);
        }
    }

    // CREATE: Save a comment using an existing connection
    // This allows the comment to participate in another transaction.
    public void save(Connection connection, Comment comment)
            throws SQLException {

        String sql = """
                INSERT INTO comments (ticket_id, comment_text)
                VALUES (?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, comment.getTicketId());
            statement.setString(2, comment.getCommentText());

            statement.executeUpdate();
        }
    }

    // READ: Find all comments for a ticket
    @Override
    public List<Comment> findByTicketId(int ticketId)
            throws SQLException {

        String sql = """
                SELECT id, ticket_id, comment_text, created_at
                FROM comments
                WHERE ticket_id = ?
                ORDER BY id
                """;

        List<Comment> comments = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, ticketId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Timestamp timestamp =
                            resultSet.getTimestamp("created_at");

                    comments.add(new Comment(
                            resultSet.getInt("id"),
                            resultSet.getInt("ticket_id"),
                            resultSet.getString("comment_text"),
                            timestamp != null
                                    ? timestamp.toLocalDateTime()
                                    : null
                    ));
                }
            }
        }

        return comments;
    }
}
