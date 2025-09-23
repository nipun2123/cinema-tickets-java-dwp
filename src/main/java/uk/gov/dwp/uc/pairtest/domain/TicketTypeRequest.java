package uk.gov.dwp.uc.pairtest.domain;

import java.util.Objects;

/**
 * Immutable Object
 */

public record TicketTypeRequest(TicketType type, int noOfTickets) {

    public TicketTypeRequest{
        Objects.requireNonNull(type, "Type must not be null");
        if( noOfTickets < 0) throw new IllegalArgumentException("noOfTickets must be >= 0");
    }

}
