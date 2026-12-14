
package com.taskdesk;

import com.taskdesk.model.Ticket;
import com.taskdesk.service.TicketManager;

import java.time.LocalDateTime;

public class TicketManagerTest {

    public static void main(String[] args) {

        TicketManager manager = new TicketManager();

        Ticket ticket = new Ticket(
                201,
                "Test Manager Integration",
                "Testing TicketManager with PostgreSQL",
                "OPEN",
                "HIGH",
                LocalDateTime.now(),
                null
        );

        // 1. CREATE
        System.out.println("\n========== CREATE ==========");
        manager.addTicket(ticket);

        // 2. READ ALL
        System.out.println("\n========== READ ALL ==========");
        manager.getAllTickets().forEach(t ->
                System.out.println(t.getId() + " - " + t.getTitle())
        );

        // 3. READ BY ID
        System.out.println("\n========== READ BY ID ==========");
        manager.findById(201).ifPresent(t ->
                System.out.println("Found: " + t.getTitle())
        );

        // 4. UPDATE STATUS
        System.out.println("\n========== UPDATE ==========");
        manager.updateStatus(201, "IN_PROGRESS");

        manager.findById(201).ifPresent(t ->
                System.out.println("New status: " + t.getStatus())
        );

        // 5. DELETE
        //System.out.println("\n========== DELETE ==========");
        //manager.deleteTicket(201);

        // 6. VERIFY DELETE
        //System.out.println("\n========== VERIFY DELETE ==========");
        //System.out.println(
        //        manager.findById(201).isEmpty()
        //                ? "Ticket successfully removed!"
        //                : "Ticket still exists!"
        //);
    }
}
