
package com.taskdesk.model;

import java.time.LocalDateTime;

public class Comment {

    private int id;
    private int ticketId;
    private String commentText;
    private LocalDateTime createdAt;

    public Comment(int id, int ticketId, String commentText,
                   LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.commentText = commentText;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getCommentText() {
        return commentText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
