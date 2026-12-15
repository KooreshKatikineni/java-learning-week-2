
package com.taskdesk.repository;

public class TicketInsertTest {

    public static void main(String[] args) {

        JdbcTicketRepository repository = new JdbcTicketRepository();

        try {

            // 1. Display all tickets
            System.out.println("========== ALL TICKETS ==========");
            repository.findAll();

            // 2. Find ticket by ID
            System.out.println("\n========== SEARCH BY ID ==========");
            repository.findById(101);

            // 3. Update ticket status
            System.out.println("\n========== UPDATE TICKET ==========");
            repository.updateStatus(101, "IN_PROGRESS");

            // 4. Verify updated ticket
            System.out.println("\n========== AFTER UPDATE ==========");
            repository.findById(101);

            // 5. Delete ticket
            System.out.println("\n========== DELETE TICKET ==========");
            repository.deleteById(101);

            // 6. Verify deletion
            System.out.println("\n========== AFTER DELETE ==========");
            repository.findById(101);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
