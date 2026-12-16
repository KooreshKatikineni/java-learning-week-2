
package com.taskdesk.repository;

import com.taskdesk.model.Comment;

import java.sql.SQLException;
import java.util.List;

public interface CommentRepository {

    void save(Comment comment) throws SQLException;

    List<Comment> findByTicketId(int ticketId) throws SQLException;
}
