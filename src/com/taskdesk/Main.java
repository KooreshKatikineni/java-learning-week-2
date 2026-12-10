
package com.taskdesk;

import com.taskdesk.model.Agent;
import com.taskdesk.model.Ticket;
import com.taskdesk.service.TicketManager;
import com.taskdesk.exception.TicketNotFoundException;
import com.taskdesk.exception.InvalidTransitionException;

import java.time.LocalDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // 1. Create Agents
        Agent agent1 = new Agent(
                1,
                "Rahul",
                "rahul@gmail.com"
        );

        Agent agent2 = new Agent(
                2,
                "Priya",
                "priya@gmail.com"
        );

        // 2. Create Tickets
        Ticket ticket1 = new Ticket(
                101,
                "Login Issue",
                "Unable to login",
                "OPEN",
                "LOW",
                LocalDateTime.of(2026, 12, 9, 10, 0),
                agent1
        );

        Ticket ticket2 = new Ticket(
                102,
                "Payment Issue",
                "Payment failed",
                "OPEN",
                "HIGH",
                LocalDateTime.of(2026, 12, 9, 11, 0),
                agent2
        );

        Ticket ticket3 = new Ticket(
                103,
                "Password Issue",
                "Unable to reset password",
                "OPEN",
                "HIGH",
                LocalDateTime.of(2026, 12, 9, 9, 0),
                agent1
        );

        Ticket ticket4 = new Ticket(
                104,
                "Profile Issue",
                "Unable to update profile",
                "OPEN",
                "MEDIUM",
                LocalDateTime.of(2026, 12, 9, 8, 0),
                agent2
        );

        // 3. Create TicketManager
        TicketManager manager = new TicketManager();

        // 4. Add Tickets
        System.out.println("\n--- ADD TICKETS ---");

        manager.addTicket(ticket1);
        manager.addTicket(ticket2);
        manager.addTicket(ticket3);
        manager.addTicket(ticket4);

        // 5. Display All Tickets
        System.out.println("\n--- ALL TICKETS ---");

        System.out.println("Total Tickets: "
                + manager.getAllTickets().size());

        // 6. Find Ticket
        System.out.println("\n--- FIND TICKET ---");

        System.out.println(
                "Found Ticket: "
                        + manager.findById(101).getTitle()
        );

        // 7. Update Ticket Status
        System.out.println("\n--- UPDATE STATUS ---");

        try {

            manager.updateStatus(101, "IN_PROGRESS");

            System.out.println(
                    "Current Status: "
                            + manager.findById(101).getStatus()
            );

            // Intentionally invalid transition
            manager.updateStatus(101, "OPEN");

        } catch (InvalidTransitionException e) {

            System.out.println("Error: " + e.getMessage());

        }

        // 8. Test Missing Ticket
        System.out.println("\n--- MISSING TICKET TEST ---");

        try {

            manager.findById(999);

        } catch (TicketNotFoundException e) {

            System.out.println("Error: " + e.getMessage());

        }

        // 9. Sort Tickets
        System.out.println("\n--- SORTED TICKETS ---");

        List<Ticket> sortedTickets =
                manager.getTicketsSortedByPriority();

        for (Ticket ticket : sortedTickets) {

            System.out.println(
                    ticket.getPriority()
                            + " - "
                            + ticket.getTitle()
                            + " - "
                            + ticket.getCreatedAt()
            );
        }

        // 10. Delete Ticket
        System.out.println("\n--- DELETE TICKET ---");

        manager.deleteTicket(104);

        System.out.println(
                "Remaining Tickets: "
                        + manager.getAllTickets().size()
        );

        // 11. Verify Deleted Ticket
        try {

            manager.findById(104);

        } catch (TicketNotFoundException e) {

            System.out.println("Verification: " + e.getMessage());

        }
    }
}
