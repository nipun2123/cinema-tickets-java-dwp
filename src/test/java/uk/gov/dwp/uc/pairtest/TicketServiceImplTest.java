package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import static org.junit.jupiter.api.Assertions.*;

class TicketServiceImplTest {

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        this.ticketService = new TicketServiceImpl();
    }

    @AfterEach
    void tearDown() {
    }

//   ------------- Invalid Paths --------------

    @Test
    void purchaseTickets_shouldThrowWhenAccountIdLessThanOrEqualToZero() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(0L, new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenAccountIdIsNull() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(null, new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenNoRequestsProvided() {
        assertThrows(InvalidPurchaseException.class, () -> ticketService.purchaseTickets(1L));
    }

    @Test
    void purchaseTickets_shouldThrowWhenRequestIsNull() {
        assertThrows(InvalidPurchaseException.class, () -> ticketService.purchaseTickets(1L, null));
    }

    @Test
    void purchaseTickets_shouldThrowWhenAllTicketCountsAreZero() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0),
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 0),
                        new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 0)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenTotalTicketsExceeds25() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 20),
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 6)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenPurchaseWithoutAdultTicket() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1),
                        new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenTicketCountsAreNegative() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketTypeRequest.Type.ADULT, -1),
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenTicketTypeIsNull() {
        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(null, 1),
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1)));
    }
}