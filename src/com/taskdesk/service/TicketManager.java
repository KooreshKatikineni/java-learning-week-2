
package com.taskdesk.service;

import com.taskdesk.model.Ticket;
import com.taskdesk.exception.TicketNotFoundException;
import com.taskdesk.exception.InvalidTransitionException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    // Find ticket by ID
    public Ticket findById(int id) {

        Ticket ticket = ticketMap.get(id);

        if (ticket == null) {
            throw new TicketNotFoundException(
                    "Ticket not found with ID: " + id
            );
        }

        return ticket;
    }

    // Update ticket status
    public void updateStatus(int id, String newStatus) {

        Ticket ticket = findById(id);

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

        Ticket ticket = findById(id);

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
}
