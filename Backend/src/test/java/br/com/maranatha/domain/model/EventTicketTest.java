package br.com.maranatha.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventTicketTest {

    @Test
    @DisplayName("Should not decrement quantity sold below zero")
    void shouldNotDecrementQuantitySoldBelowZero() {
        EventTicket ticket = new EventTicket();
        ticket.setQuantitySold(0);

        ticket.restoreTicket();

        assertEquals(0, ticket.getQuantitySold());
    }
}
