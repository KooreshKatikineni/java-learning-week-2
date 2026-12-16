
package com.taskdesk.repository;

import com.taskdesk.model.Agent;
import com.taskdesk.model.Ticket;

import java.util.List;
import java.util.Optional;

public class TicketInsertTest {

    public static void main(String[] args) {

        JdbcTicketRepository repository = new JdbcTicketRepository();

        try {

            // 1. Display all tickets with assigned agents
            System.out.println("========== ALL TICKETS ==========");

            List<Ticket> tickets = repository.findAll();

            for (Ticket ticket : tickets) {
                displayTicket(ticket);
            }

            // 2. Find ticket 101
            System.out.println("\n========== SEARCH TICKET 101 ==========");

            Optional<Ticket> result = repository.findById(101);

            if (result.isPresent()) {
                displayTicket(result.get());
            } else {
                System.out.println("Ticket not found.");
            }

            // 3. Find ticket 102
            System.out.println("\n========== SEARCH TICKET 102 ==========");

            Optional<Ticket> result2 = repository.findById(102);

            if (result2.isPresent()) {
                displayTicket(result2.get());
            } else {
                System.out.println("Ticket not found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void displayTicket(Ticket ticket) {

        System.out.println("Ticket ID: " + ticket.getId());
        System.out.println("Title: " + ticket.getTitle());
        System.out.println("Status: " + ticket.getStatus());

        Agent agent = ticket.getAssignedAgent();

        if (agent != null) {
            System.out.println("Assigned Agent: " + agent.getName());
            System.out.println("Agent Email: " + agent.getEmail());
        } else {
            System.out.println("Assigned Agent: Not assigned");
        }

        System.out.println("----------------------------");
    }
}
