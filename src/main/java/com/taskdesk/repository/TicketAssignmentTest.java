
package com.taskdesk.repository;

import com.taskdesk.model.Agent;
import com.taskdesk.model.Ticket;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

public class TicketAssignmentTest {

    public static void main(String[] args) {

        JdbcTicketRepository repository = new JdbcTicketRepository();

        Agent rahul = new Agent(
                1,
                "Rahul",
                "rahul@taskdesk.com"
        );

        Ticket ticket = new Ticket(
                301,
                "JDBC Assignment Test",
                "Testing ticket insertion with an assigned agent",
                "OPEN",
                "HIGH",
                LocalDateTime.now(),
                rahul
        );

        try {
            // Save ticket
            repository.save(ticket);
            System.out.println("Ticket saved successfully!");

            // Retrieve ticket
            Optional<Ticket> savedTicket = repository.findById(301);

            if (savedTicket.isPresent()) {
                Ticket result = savedTicket.get();

                System.out.println("Ticket ID: " + result.getId());
                System.out.println("Title: " + result.getTitle());
                System.out.println("Status: " + result.getStatus());

                if (result.getAssignedAgent() != null) {
                    System.out.println(
                            "Assigned Agent: "
                                    + result.getAssignedAgent().getName()
                    );

                    System.out.println(
                            "Agent Email: "
                                    + result.getAssignedAgent().getEmail()
                    );
                }
            } else {
                System.out.println("Ticket not found!");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
