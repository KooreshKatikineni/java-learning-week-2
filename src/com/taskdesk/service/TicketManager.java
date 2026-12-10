
package com.taskdesk.service;

import com.taskdesk.model.Ticket;
import com.taskdesk.exception.TicketNotFoundException;
import com.taskdesk.exception.InvalidTransitionException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.math.BigDecimal;

public class TicketManager {

    private List<Ticket> tickets = new ArrayList<>();
    private Map<Integer, Ticket> ticketMap = new HashMap<>();

    // Add ticket
    public void addTicket(Ticket ticket) {

        if (ticketMap.containsKey(ticket.getId())) {
            throw new IllegalArgumentException(
                    "Ticket ID already exists: " + ticket.getId()
            );
        }

        tickets.add(ticket);
        ticketMap.put(ticket.getId(), ticket);

        System.out.println("Ticket added successfully!");
    }

    // Get all tickets
    public List<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    // Find ticket by ID using Optional
    public Optional<Ticket> findById(int id) {

        return Optional.ofNullable(ticketMap.get(id));
    }

    // Get ticket or throw exception if not found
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

        ticket.setStatus(newStatus);

        System.out.println("Status updated successfully!");
    }

    // Delete ticket
    public void deleteTicket(int id) {

        Ticket ticket = getTicketOrThrow(id);

        ticketMap.remove(id);
        tickets.remove(ticket);

        System.out.println("Ticket deleted successfully!");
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

        List<Ticket> sortedTickets = new ArrayList<>(tickets);

        sortedTickets.sort(
                Comparator.comparingInt(
                        (Ticket ticket) ->
                                getPriorityRank(ticket.getPriority())
                ).thenComparing(Ticket::getCreatedAt)
        );

        return sortedTickets;
    }

    // Get HIGH priority tickets using filter()
    public List<Ticket> getHighPriorityTickets() {

        return tickets.stream()
                .filter(ticket ->
                        ticket.getPriority().equals("HIGH"))
                .collect(Collectors.toList());
    }

    // Get ticket titles using map()
    public List<String> getTicketTitles() {

        return tickets.stream()
                .map(Ticket::getTitle)
                .collect(Collectors.toList());
    }

    // Sort tickets by title using sorted()
    public List<Ticket> getTicketsSortedByTitle() {

        return tickets.stream()
                .sorted(Comparator.comparing(Ticket::getTitle))
                .collect(Collectors.toList());
    }

    // Count OPEN tickets using count()
    public long countOpenTickets() {

        return tickets.stream()
                .filter(ticket ->
                        ticket.getStatus().equals("OPEN"))
                .count();
    }

    // Get tickets created within a date range
    public List<Ticket> getTicketsByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return tickets.stream()
                .filter(ticket ->
                        !ticket.getCreatedAt().isBefore(startDate)
                                && !ticket.getCreatedAt().isAfter(endDate))
                .collect(Collectors.toList());
    }

    // Calculate total estimated cost of all tickets
    public BigDecimal getTotalEstimatedCost() {

        return tickets.stream()
                .map(Ticket::getEstimatedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
