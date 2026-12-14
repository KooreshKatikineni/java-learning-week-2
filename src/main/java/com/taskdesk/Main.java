
package com.taskdesk;

import com.taskdesk.model.Agent;
import com.taskdesk.model.Ticket;
import com.taskdesk.service.TicketManager;
import com.taskdesk.exception.InvalidTransitionException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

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

        // 3. Assign estimated costs BEFORE adding tickets
        ticket1.setEstimatedCost(new BigDecimal("500.50"));
        ticket2.setEstimatedCost(new BigDecimal("1200.75"));
        ticket3.setEstimatedCost(new BigDecimal("800.25"));
        ticket4.setEstimatedCost(new BigDecimal("300.00"));

        // 4. Create TicketManager
        TicketManager manager = new TicketManager();

        // 5. Add Tickets
        System.out.println("\n--- ADD TICKETS ---");

        manager.addTicket(ticket1);
        manager.addTicket(ticket2);
        manager.addTicket(ticket3);
        manager.addTicket(ticket4);

        // 6. Display All Tickets
        System.out.println("\n--- ALL TICKETS ---");

        System.out.println(
                "Total Tickets: " + manager.getAllTickets().size()
        );

        // 7. Find Ticket using Optional
        System.out.println("\n--- FIND TICKET ---");

        Optional<Ticket> foundTicket = manager.findById(101);

        foundTicket.ifPresent(ticket ->
                System.out.println(
                        "Found Ticket: " + ticket.getTitle()
                )
        );

        // 8. Update Ticket Status
        System.out.println("\n--- UPDATE STATUS ---");

        try {

            manager.updateStatus(101, "IN_PROGRESS");

            manager.findById(101).ifPresent(ticket ->
                    System.out.println(
                            "Current Status: " + ticket.getStatus()
                    )
            );

            // Intentionally invalid transition
            manager.updateStatus(101, "OPEN");

        } catch (InvalidTransitionException e) {

            System.out.println("Error: " + e.getMessage());

        }

        // 9. Test Optional with a missing ticket
        System.out.println("\n--- OPTIONAL MISSING TICKET TEST ---");

        Optional<Ticket> missingTicket = manager.findById(999);

        System.out.println(
                "Ticket 999 found? " + missingTicket.isPresent()
        );

        String missingTitle = missingTicket
                .map(Ticket::getTitle)
                .orElse("Ticket not found");

        System.out.println(missingTitle);

        // 10. Sort Tickets by Priority
        System.out.println("\n--- SORTED TICKETS ---");

        List<Ticket> sortedTickets =
                manager.getTicketsSortedByPriority();

        sortedTickets.forEach(ticket ->
                System.out.println(
                        ticket.getPriority() + " - " +
                                ticket.getTitle() + " - " +
                                ticket.getCreatedAt()
                )
        );

        // 11. HIGH Priority Report
        System.out.println("\n--- HIGH PRIORITY REPORT ---");

        manager.getHighPriorityTickets().forEach(ticket ->
                System.out.println(
                        ticket.getId() + " - " + ticket.getTitle()
                )
        );

        // 12. Ticket Titles
        System.out.println("\n--- TICKET TITLES ---");

        manager.getTicketTitles().forEach(System.out::println);

        // 13. Sort Tickets by Title
        System.out.println("\n--- SORTED BY TITLE ---");

        manager.getTicketsSortedByTitle().forEach(ticket ->
                System.out.println(ticket.getTitle())
        );

        // 14. Count OPEN Tickets
        System.out.println("\n--- OPEN TICKET COUNT ---");

        System.out.println(manager.countOpenTickets());

        // 15. Calculate Total Estimated Cost
        System.out.println("\n--- TOTAL ESTIMATED COST ---");

        System.out.println(
                manager.getTotalEstimatedCost()
        );

        // 16. Tickets by Date Range
        System.out.println("\n--- TICKETS BY DATE RANGE ---");

        LocalDateTime startDate =
                LocalDateTime.of(2026, 12, 9, 9, 0);

        LocalDateTime endDate =
                LocalDateTime.of(2026, 12, 9, 11, 0);

        manager.getTicketsByDateRange(startDate, endDate)
                .forEach(ticket ->
                        System.out.println(ticket.getTitle())
                );

        // 17. Delete Ticket
        System.out.println("\n--- DELETE TICKET ---");

        manager.deleteTicket(104);

        System.out.println(
                "Remaining Tickets: " +
                        manager.getAllTickets().size()
        );

        // 18. Verify Deleted Ticket using Optional
        System.out.println("\n--- VERIFY DELETED TICKET ---");

        System.out.println(
                "Ticket 104 exists? " +
                        manager.findById(104).isPresent()
        );
    }
}
