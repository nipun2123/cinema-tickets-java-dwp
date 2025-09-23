package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TicketServiceImplTest {

    private TicketPaymentService ticketPaymentService;
    private SeatReservationService seatReservationService;

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketPaymentService = Mockito.mock(TicketPaymentService.class);
        seatReservationService = Mockito.mock(SeatReservationService.class);
        ticketService = new TicketServiceImpl();
    }

    @AfterEach
    void tearDown() {
    }

//   ------------- Invalid Requests --------------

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
        assertThrows(IllegalArgumentException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketTypeRequest.Type.ADULT, -1),
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1)));
    }

    @Test
    void purchaseTickets_shouldThrowWhenTicketTypeIsNull() {
        assertThrows(NullPointerException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(null, 1),
                        new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1)));
    }

//    ------------- Happy Paths --------------

    @Test
    void purchaseTickets_shouldNotThrowWhenAccountIdGraterThanZero() {
        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1)));
    }

    @Test
    void purchaseTickets_shouldNotThrowWhenValidAdultTicket() {
        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1)));
    }

    @Test
    void purchaseTickets_shouldNotThrowWhenValidAdultAndChildTickets() {
        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2),
                new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 3)));
    }

    @Test
    void purchaseTickets_shouldNotThrowWhenValidAdultAndInfantTickets() {
        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2),
                new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 3)));
    }

    @Test
    void purchaseTickets_shouldNotThrowWhenValidAdultChildAndInfantTickets() {
        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2),
                new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 3),
                new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1)));
    }

    @Test
    void purchaseTickets_shouldNoThrowWhenTotalTicketsLessThanOrEqual25() {
        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 15),
                new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 5),
                new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 5)));
    }

    @Test
    void purchaseTickets_shouldCalculateCorrectAmountAndSeatsForAdultTickets() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);

        ticketService.purchaseTickets(999L, adultTicket);

        verify(ticketPaymentService, times(1)).makePayment(999L, 50);
        verify(seatReservationService, times(1)).reserveSeat(999L, 2);
        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldCalculateCorrectAmountAndSeatsForAdultAndChildTickets() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest childTicket = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);

        ticketService.purchaseTickets(999L, adultTicket, childTicket);

        verify(ticketPaymentService, times(1)).makePayment(999L, 65);
        verify(seatReservationService, times(1)).reserveSeat(999L, 3);
        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldCalculateCorrectAmountAndSeatsForAdultAndInfantTickets() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest infantTicket = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        ticketService.purchaseTickets(999L, adultTicket, infantTicket);

        verify(ticketPaymentService, times(1)).makePayment(999L, 50);
        verify(seatReservationService, times(1)).reserveSeat(999L, 2);
        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldCalculateCorrectAmountAndSeatsForAdultChildAndInfantTickets() {
        TicketTypeRequest adultTicket = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest childTicket = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest infantTicket = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        ticketService.purchaseTickets(999L, adultTicket, childTicket, infantTicket);

        verify(ticketPaymentService, times(1)).makePayment(999L, 65);
        verify(seatReservationService, times(1)).reserveSeat(999L, 3);
        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }


}