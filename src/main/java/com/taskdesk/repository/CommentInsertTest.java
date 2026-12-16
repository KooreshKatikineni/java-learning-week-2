
package com.taskdesk.repository;

import com.taskdesk.model.Comment;

import java.util.List;

public class CommentInsertTest {

    public static void main(String[] args) {

        JdbcCommentRepository repository =
                new JdbcCommentRepository();

        try {

            // 1. Save a new comment
            System.out.println("========== SAVE COMMENT ==========");

            Comment comment = new Comment(
                    0,
                    101,
                    "Issue investigation completed. Working on the fix.",
                    null
            );

            repository.save(comment);

            System.out.println("Comment saved successfully!");

            // 2. Retrieve comments for ticket 101
            System.out.println("\n========== COMMENTS FOR TICKET 101 ==========");

            List<Comment> comments = repository.findByTicketId(101);

            for (Comment savedComment : comments) {

                System.out.println("Comment ID: " + savedComment.getId());
                System.out.println("Ticket ID: " + savedComment.getTicketId());
                System.out.println("Comment: " + savedComment.getCommentText());
                System.out.println("Created At: " + savedComment.getCreatedAt());
                System.out.println("----------------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
