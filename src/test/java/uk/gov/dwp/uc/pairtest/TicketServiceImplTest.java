package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketType;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class TicketServiceImplTest {

    private TicketPaymentService ticketPaymentService;
    private SeatReservationService seatReservationService;

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketPaymentService = mock(TicketPaymentService.class);
        seatReservationService = mock(SeatReservationService.class);
        ticketService = new TicketServiceImpl(ticketPaymentService, seatReservationService);
    }

//   ------------- Invalid Requests --------------

    @ParameterizedTest
    @CsvSource({
            "0",
            "-1",
            "-3",
            "-10",
            "-50",
            "-9999999"
    })
    void purchaseTickets_shouldThrowWhenAccountIdLessThanOrEqualToZero(long accountId) {

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(accountId, new TicketTypeRequest(TicketType.ADULT, 1)));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldThrowWhenAccountIdIsNull() {

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(null, new TicketTypeRequest(TicketType.ADULT, 1)));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldThrowWhenNoRequestsProvided() {

        assertThrows(InvalidPurchaseException.class, () -> ticketService.purchaseTickets(1L));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldThrowWhenRequestIsNull() {

        assertThrows(InvalidPurchaseException.class, () -> ticketService.purchaseTickets(1L, (TicketTypeRequest) null));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @ParameterizedTest
    @CsvSource({
            "-1",
            "-3",
            "-10",
            "-50",
            "-9999999"
    })
    void purchaseTickets_shouldThrowWhenTicketCountsAreNegative(int ticketCount) {

        assertThrows(IllegalArgumentException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketType.ADULT, ticketCount),
                        new TicketTypeRequest(TicketType.CHILD, 1)));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldThrowWhenTicketTypeIsNull() {

        assertThrows(NullPointerException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(null, 1),
                        new TicketTypeRequest(TicketType.CHILD, 1)));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @Test
    void purchaseTickets_shouldThrowWhenAllTicketCountsAreZero() {

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L,
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.CHILD, 0),
                        new TicketTypeRequest(TicketType.INFANT, 0)));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    @ParameterizedTest
    @MethodSource("invalidRequestsWithTotalTicketsExceeds25")
    void purchaseTickets_shouldThrowWhenTotalTicketsExceeds25(TicketTypeRequest... ticketTypeRequests) {

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L, ticketTypeRequests));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    static Stream<Arguments> invalidRequestsWithTotalTicketsExceeds25() {

        return Stream.of(
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 1),
                        new TicketTypeRequest(TicketType.CHILD, 20),
                        new TicketTypeRequest(TicketType.INFANT, 5),
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.INFANT, 1),
                        new TicketTypeRequest(TicketType.ADULT, 25)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 26)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.CHILD, 0),
                        new TicketTypeRequest(TicketType.ADULT, 26)
                })
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRequestsWithoutAdultTicket")
    void purchaseTickets_shouldThrowWhenPurchaseWithoutAdultTicket(TicketTypeRequest... ticketTypeRequests) {

        assertThrows(InvalidPurchaseException.class,
                () -> ticketService.purchaseTickets(1L, ticketTypeRequests));

        verifyNoInteractions(ticketPaymentService, seatReservationService);
    }

    static Stream<Arguments> invalidRequestsWithoutAdultTicket() {

        return Stream.of(
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.CHILD, 1),
                        new TicketTypeRequest(TicketType.CHILD, 5),
                        new TicketTypeRequest(TicketType.INFANT, 2),
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.CHILD, 10),
                        new TicketTypeRequest(TicketType.INFANT, 1)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.INFANT, 5)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.CHILD, 2)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.INFANT, 1),
                        new TicketTypeRequest(TicketType.CHILD, 0)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.CHILD, 2),
                        new TicketTypeRequest(TicketType.INFANT, 3),
                        new TicketTypeRequest(TicketType.ADULT, 0)
                })
        );
    }

//    ------------- Happy Paths --------------

    @ParameterizedTest
    @CsvSource({
            "1",
            "5",
            "10",
            "50",
            "100000000",
            "99999999999999999"
    })
    void purchaseTickets_shouldNotThrowWhenAccountIdGreaterThanZero(long accountId) {

        assertDoesNotThrow(() -> ticketService.purchaseTickets(accountId,
                new TicketTypeRequest(TicketType.ADULT, 1)));
    }

    @ParameterizedTest
    @MethodSource("validRequestsWithTotalTicketsLessThan25")
    void purchaseTickets_shouldNotThrowWhenTotalTicketsLessThanOrEqualTo25(TicketTypeRequest... ticketTypeRequests) {

        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L, ticketTypeRequests));
    }

    static Stream<Arguments> validRequestsWithTotalTicketsLessThan25() {

        return Stream.of(
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 1),
                        new TicketTypeRequest(TicketType.CHILD, 18),
                        new TicketTypeRequest(TicketType.INFANT, 4),
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.INFANT, 1),
                        new TicketTypeRequest(TicketType.ADULT, 24),
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.INFANT, 1),
                        new TicketTypeRequest(TicketType.CHILD, 0),
                        new TicketTypeRequest(TicketType.ADULT, 24)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 25)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 5),
                        new TicketTypeRequest(TicketType.CHILD, 10),
                        new TicketTypeRequest(TicketType.ADULT, 10),
                        new TicketTypeRequest(TicketType.INFANT, 0),
                })
        );
    }

    @ParameterizedTest
    @MethodSource("validRequestsWithAdultTicket")
    void purchaseTickets_shouldNotThrowWhenHaveAtLeastOneAdultTicket(TicketTypeRequest... ticketTypeRequests) {

        assertDoesNotThrow(() -> ticketService.purchaseTickets(1L,ticketTypeRequests));
    }

    static Stream<Arguments> validRequestsWithAdultTicket() {

        return Stream.of(
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 1),
                        new TicketTypeRequest(TicketType.CHILD, 5),
                        new TicketTypeRequest(TicketType.INFANT, 2),
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.INFANT, 1),
                        new TicketTypeRequest(TicketType.ADULT, 10)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 1)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.CHILD, 2),
                        new TicketTypeRequest(TicketType.ADULT, 1)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.ADULT, 1),
                        new TicketTypeRequest(TicketType.INFANT, 0),
                        new TicketTypeRequest(TicketType.CHILD, 0)
                }),
                Arguments.arguments((Object) new TicketTypeRequest[] {
                        new TicketTypeRequest(TicketType.CHILD, 2),
                        new TicketTypeRequest(TicketType.INFANT, 3),
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.ADULT, 0),
                        new TicketTypeRequest(TicketType.ADULT, 1)
                })
        );
    }

    @ParameterizedTest
    @MethodSource("validRequestsWithExpectedAmountAndSeats")
    void purchaseTickets_shouldCalculateCorrectAmountAndSeats(int expectedAmount, int expectedSeats, TicketTypeRequest... ticketTypeRequests) {

        ticketService.purchaseTickets(999L, ticketTypeRequests);

        verify(ticketPaymentService).makePayment(999L, expectedAmount);
        verify(seatReservationService).reserveSeat(999L, expectedSeats);
        verifyNoMoreInteractions(ticketPaymentService, seatReservationService);
    }


    static Stream<Arguments> validRequestsWithExpectedAmountAndSeats() {

        return Stream.of(
                Arguments.arguments(
                        5000,
                        2,
                        new TicketTypeRequest[] { new TicketTypeRequest(TicketType.ADULT, 2) }
                ),
                Arguments.arguments(
                        6500,
                        3,
                        new TicketTypeRequest[] {
                                new TicketTypeRequest(TicketType.ADULT, 2),
                                new TicketTypeRequest(TicketType.CHILD, 1)
                        }
                ),
                Arguments.arguments(
                        5000,
                        2,
                        new TicketTypeRequest[] {
                                new TicketTypeRequest(TicketType.ADULT, 2),
                                new TicketTypeRequest(TicketType.INFANT, 1)
                        }
                ),
                Arguments.arguments(
                        6500,
                        3,
                        new TicketTypeRequest[] {
                                new TicketTypeRequest(TicketType.ADULT, 2),
                                new TicketTypeRequest(TicketType.CHILD, 1),
                                new TicketTypeRequest(TicketType.INFANT, 1)
                        }
                ),
                Arguments.arguments(
                        2500,
                        1,
                        new TicketTypeRequest[] {
                                new TicketTypeRequest(TicketType.ADULT, 1),
                                new TicketTypeRequest(TicketType.ADULT, 0),
                                new TicketTypeRequest(TicketType.CHILD, 0),
                                new TicketTypeRequest(TicketType.INFANT, 0)
                        }
                )
        );
    }
}