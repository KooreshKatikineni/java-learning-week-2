
package com.taskdesk.service;

import com.taskdesk.config.DBConnection;
import com.taskdesk.model.Comment;
import com.taskdesk.model.Ticket;
import com.taskdesk.repository.TicketRepository;
import com.taskdesk.repository.JdbcTicketRepository;
import com.taskdesk.repository.JdbcCommentRepository;
import com.taskdesk.exception.TicketNotFoundException;
import com.taskdesk.exception.InvalidTransitionException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class TicketManager {

    private final TicketRepository repository;

    // Default constructor: Uses PostgreSQL repository
    public TicketManager() {
        this.repository = new JdbcTicketRepository();
    }

    // Constructor injection: Allows us to pass a different repository
    public TicketManager(TicketRepository repository) {
        this.repository = repository;
    }

    // Add ticket
    public void addTicket(Ticket ticket) {

        try {
            if (repository.findById(ticket.getId()).isPresent()) {
                throw new IllegalArgumentException(
                        "Ticket ID already exists: " + ticket.getId()
                );
            }

            repository.save(ticket);
            System.out.println("Ticket added successfully!");

        } catch (SQLException e) {
            throw new RuntimeException("Unable to save ticket", e);
        }
    }

    // Get all tickets
    public List<Ticket> getAllTickets() {

        try {
            return repository.findAll();

        } catch (SQLException e) {
            throw new RuntimeException("Unable to fetch tickets", e);
        }
    }

    // Find ticket by ID
    public Optional<Ticket> findById(int id) {

        try {
            return repository.findById(id);

        } catch (SQLException e) {
            throw new RuntimeException("Unable to find ticket", e);
        }
    }

    // Get ticket or throw exception
    private Ticket getTicketOrThrow(int id) {

        return findById(id).orElseThrow(() ->
                new TicketNotFoundException(
                        "Ticket not found with ID: " + id
                )
        );
    }

    // Update ticket status
    public void updateStatus(int id, String newStatus) {

        Ticket ticket = getTicketOrThrow(id);

        String currentStatus = ticket.getStatus();

        boolean validTransition =
                (currentStatus.equals("OPEN")
                        && newStatus.equals("IN_PROGRESS"))
                        ||
                        (currentStatus.equals("IN_PROGRESS")
                                && newStatus.equals("RESOLVED"));

        if (!validTransition) {
            throw new InvalidTransitionException(
                    "Cannot change status from "
                            + currentStatus + " to " + newStatus
            );
        }

        try {
            repository.updateStatus(id, newStatus);
            System.out.println("Status updated successfully!");

        } catch (SQLException e) {
            throw new RuntimeException("Unable to update ticket", e);
        }
    }

    // Delete ticket
    public void deleteTicket(int id) {

        getTicketOrThrow(id);

        try {
            repository.deleteById(id);
            System.out.println("Ticket deleted successfully!");

        } catch (SQLException e) {
            throw new RuntimeException("Unable to delete ticket", e);
        }
    }

    // Assign an agent and add a system comment in one transaction
    public void assignAndComment(
            int ticketId,
            int agentId,
            String commentText
    ) {

        JdbcTicketRepository ticketRepository =
                new JdbcTicketRepository();

        JdbcCommentRepository commentRepository =
                new JdbcCommentRepository();

        try (Connection connection = DBConnection.getConnection()) {

            // Start transaction
            connection.setAutoCommit(false);

            try {

                // Step 1: Assign agent to ticket
                boolean updated = ticketRepository.assignAgent(
                        connection,
                        ticketId,
                        agentId
                );

                if (!updated) {
                    throw new TicketNotFoundException(
                            "Ticket not found with ID: " + ticketId
                    );
                }

                // Step 2: Insert system comment
                Comment comment = new Comment(
                        0,
                        ticketId,
                        commentText,
                        LocalDateTime.now()
                );

                commentRepository.save(connection, comment);

                // Step 3: Commit both operations
                connection.commit();

                System.out.println(
                        "Agent assigned and comment added successfully!"
                );

            } catch (SQLException | RuntimeException e) {

                // If either operation fails, undo both operations
                connection.rollback();

                throw e;
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to assign agent and add comment",
                    e
            );
        }
    }

    // Get priority rank
    private int getPriorityRank(String priority) {

        switch (priority) {
            case "HIGH":
                return 1;
            case "MEDIUM":
                return 2;
            case "LOW":
                return 3;
            default:
                return 4;
        }
    }

    // Sort tickets by priority and creation time
    public List<Ticket> getTicketsSortedByPriority() {

        List<Ticket> sortedTickets =
                new ArrayList<>(getAllTickets());

        sortedTickets.sort(
                Comparator.comparingInt(
                        (Ticket ticket) ->
                                getPriorityRank(ticket.getPriority())
                ).thenComparing(
                        Ticket::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
        );

        return sortedTickets;
    }

    // Get HIGH priority tickets
    public List<Ticket> getHighPriorityTickets() {

        return getAllTickets().stream()
                .filter(ticket ->
                        ticket.getPriority().equals("HIGH"))
                .collect(Collectors.toList());
    }

    // Get ticket titles
    public List<String> getTicketTitles() {

        return getAllTickets().stream()
                .map(Ticket::getTitle)
                .collect(Collectors.toList());
    }

    // Sort tickets by title
    public List<Ticket> getTicketsSortedByTitle() {

        return getAllTickets().stream()
                .sorted(Comparator.comparing(Ticket::getTitle))
                .collect(Collectors.toList());
    }

    // Count OPEN tickets
    public long countOpenTickets() {

        return getAllTickets().stream()
                .filter(ticket ->
                        ticket.getStatus().equals("OPEN"))
                .count();
    }

    // Get tickets within date range
    public List<Ticket> getTicketsByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return getAllTickets().stream()
                .filter(ticket ->
                        ticket.getCreatedAt() != null
                                && !ticket.getCreatedAt().isBefore(startDate)
                                && !ticket.getCreatedAt().isAfter(endDate))
                .collect(Collectors.toList());
    }

    // Calculate total estimated cost
    public BigDecimal getTotalEstimatedCost() {

        return getAllTickets().stream()
                .map(Ticket::getEstimatedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
