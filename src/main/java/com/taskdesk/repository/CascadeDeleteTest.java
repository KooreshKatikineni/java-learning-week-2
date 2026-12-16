
package com.taskdesk.repository;

import com.taskdesk.model.Comment;

import java.sql.SQLException;
import java.util.List;

public class CascadeDeleteTest {

    public static void main(String[] args) {

        JdbcTicketRepository ticketRepository =
                new JdbcTicketRepository();

        JdbcCommentRepository commentRepository =
                new JdbcCommentRepository();

        try {
            // Check comments before deletion
            List<Comment> before =
                    commentRepository.findByTicketId(302);

            System.out.println(
                    "Comments before deletion: " + before.size()
            );

            // Delete ticket
            boolean deleted = ticketRepository.deleteById(302);

            System.out.println(
                    "Ticket deleted: " + deleted
            );

            // Check comments after deletion
            List<Comment> after =
                    commentRepository.findByTicketId(302);

            System.out.println(
                    "Comments after deletion: " + after.size()
            );

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
