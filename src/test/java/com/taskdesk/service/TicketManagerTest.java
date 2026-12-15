
package com.taskdesk.service;

import com.taskdesk.exception.InvalidTransitionException;
import com.taskdesk.model.Ticket;
import com.taskdesk.repository.InMemoryTicketRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicketManagerTest {

    private TicketManager ticketManager;

    @BeforeEach
    void setUp() {
        ticketManager = new TicketManager(new InMemoryTicketRepository());
    }

    @Test
    void shouldAddTicketSuccessfully() {
        Ticket ticket = new Ticket(101, "Login Issue", "Unable to login",
                "OPEN", "HIGH", LocalDateTime.now(), null);
        ticketManager.addTicket(ticket);
        assertTrue(ticketManager.findById(101).isPresent());
    }

    @Test
    void shouldAllowValidStatusTransition() {
        Ticket ticket = new Ticket(102, "Payment Issue", "Payment failed",
                "OPEN", "HIGH", LocalDateTime.now(), null);
        ticketManager.addTicket(ticket);
        ticketManager.updateStatus(102, "IN_PROGRESS");
        assertEquals("IN_PROGRESS", ticketManager.findById(102).get().getStatus());
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        Ticket ticket = new Ticket(103, "Email Issue", "Email not working",
                "OPEN", "MEDIUM", LocalDateTime.now(), null);
        ticketManager.addTicket(ticket);
        assertThrows(InvalidTransitionException.class,
                () -> ticketManager.updateStatus(103, "CLOSED"));
    }

    @Test
    void shouldFindTicketById() {
        Ticket ticket = new Ticket(104, "Network Issue", "Network disconnected",
                "OPEN", "LOW", LocalDateTime.now(), null);
        ticketManager.addTicket(ticket);
        assertTrue(ticketManager.findById(104).isPresent());
        assertEquals("Network Issue", ticketManager.findById(104).get().getTitle());
    }

    @Test
    void shouldDeleteTicketSuccessfully() {
        Ticket ticket = new Ticket(105, "Printer Issue", "Printer not working",
                "OPEN", "MEDIUM", LocalDateTime.now(), null);
        ticketManager.addTicket(ticket);
        ticketManager.deleteTicket(105);
        assertFalse(ticketManager.findById(105).isPresent());
    }

    @Test
    void shouldSortTicketsByPriority() {
        ticketManager.addTicket(new Ticket(106, "Low Priority", "Low",
                "OPEN", "LOW", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(107, "High Priority", "High",
                "OPEN", "HIGH", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(108, "Medium Priority", "Medium",
                "OPEN", "MEDIUM", LocalDateTime.now(), null));

        List<Ticket> tickets = ticketManager.getTicketsSortedByPriority();
        assertEquals("HIGH", tickets.get(0).getPriority());
        assertEquals("MEDIUM", tickets.get(1).getPriority());
        assertEquals("LOW", tickets.get(2).getPriority());
    }

    @Test
    void shouldReturnOnlyHighPriorityTickets() {
        ticketManager.addTicket(new Ticket(109, "Urgent Issue", "Urgent",
                "OPEN", "HIGH", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(110, "Normal Issue", "Normal",
                "OPEN", "MEDIUM", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(111, "Minor Issue", "Minor",
                "OPEN", "LOW", LocalDateTime.now(), null));

        List<Ticket> tickets = ticketManager.getHighPriorityTickets();
        assertEquals(1, tickets.size());
        assertEquals("HIGH", tickets.get(0).getPriority());
    }

    @Test
    void shouldSortTicketsByTitle() {
        ticketManager.addTicket(new Ticket(112, "Zebra Issue", "Last",
                "OPEN", "LOW", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(113, "Apple Issue", "First",
                "OPEN", "HIGH", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(114, "Mango Issue", "Middle",
                "OPEN", "MEDIUM", LocalDateTime.now(), null));

        List<Ticket> tickets = ticketManager.getTicketsSortedByTitle();
        assertEquals("Apple Issue", tickets.get(0).getTitle());
        assertEquals("Mango Issue", tickets.get(1).getTitle());
        assertEquals("Zebra Issue", tickets.get(2).getTitle());
    }

    @Test
    void shouldCountOnlyOpenTickets() {
        ticketManager.addTicket(new Ticket(115, "Login Issue", "Login",
                "OPEN", "HIGH", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(116, "Payment Issue", "Payment",
                "IN_PROGRESS", "MEDIUM", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(117, "Email Issue", "Email",
                "OPEN", "LOW", LocalDateTime.now(), null));

        assertEquals(2, ticketManager.countOpenTickets());
    }

    @Test
    void shouldFilterTicketsByDateRange() {
        LocalDateTime startDate = LocalDateTime.of(2026, 12, 10, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2026, 12, 15, 23, 59);

        ticketManager.addTicket(new Ticket(118, "Inside Range", "Within dates",
                "OPEN", "HIGH", LocalDateTime.of(2026, 12, 12, 10, 0), null));
        ticketManager.addTicket(new Ticket(119, "Outside Range", "Before dates",
                "OPEN", "LOW", LocalDateTime.of(2026, 12, 5, 10, 0), null));

        List<Ticket> tickets =
                ticketManager.getTicketsByDateRange(startDate, endDate);

        assertEquals(1, tickets.size());
        assertEquals("Inside Range", tickets.get(0).getTitle());
    }

    @Test
    void shouldCalculateTotalEstimatedCost() {
        Ticket firstTicket = new Ticket(120, "Laptop Issue", "Laptop repair",
                "OPEN", "HIGH", LocalDateTime.now(), null);
        Ticket secondTicket = new Ticket(121, "Monitor Issue", "Monitor repair",
                "OPEN", "MEDIUM", LocalDateTime.now(), null);

        firstTicket.setEstimatedCost(new BigDecimal("1500.50"));
        secondTicket.setEstimatedCost(new BigDecimal("2500.75"));

        ticketManager.addTicket(firstTicket);
        ticketManager.addTicket(secondTicket);

        assertEquals(new BigDecimal("4001.25"),
                ticketManager.getTotalEstimatedCost());
    }

    @Test
    void shouldReturnEmptyListWhenNoTicketsExist() {
        assertTrue(ticketManager.getAllTickets().isEmpty());
    }

    @Test
    void shouldReturnEmptyOptionalForUnknownTicketId() {
        assertTrue(ticketManager.findById(999).isEmpty());
    }

    @Test
    void shouldReturnAllTicketTitles() {
        ticketManager.addTicket(new Ticket(122, "Login Issue", "Login",
                "OPEN", "HIGH", LocalDateTime.now(), null));
        ticketManager.addTicket(new Ticket(123, "Payment Issue", "Payment",
                "OPEN", "MEDIUM", LocalDateTime.now(), null));

        List<String> titles = ticketManager.getTicketTitles();

        assertEquals(2, titles.size());
        assertTrue(titles.contains("Login Issue"));
        assertTrue(titles.contains("Payment Issue"));
    }

    @Test
    void shouldAllowInProgressToResolvedTransition() {
        Ticket ticket = new Ticket(124, "Server Issue", "Server is down",
                "OPEN", "HIGH", LocalDateTime.now(), null);

        ticketManager.addTicket(ticket);
        ticketManager.updateStatus(124, "IN_PROGRESS");
        ticketManager.updateStatus(124, "RESOLVED");

        assertEquals("RESOLVED",
                ticketManager.findById(124).get().getStatus());
    }
}
