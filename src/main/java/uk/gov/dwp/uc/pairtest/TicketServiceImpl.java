package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import java.util.Arrays;
import java.util.Objects;

public class TicketServiceImpl implements TicketService {
    /**
     * Should only have private methods other than the one below.
     */

    private static final int MAX_TICKETS = 25;
    private static final int ADULT_TICKET_PRICE_IN_PENCE = 2500;
    private static final int CHILD_TICKET_PRICE_IN_PENCE = 1500;

    private final TicketPaymentService ticketPaymentService;
    private final SeatReservationService seatReservationService;

    public TicketServiceImpl(TicketPaymentService ticketPaymentService, SeatReservationService seatReservationService) {
        this.ticketPaymentService = Objects.requireNonNull(ticketPaymentService);
        this.seatReservationService = Objects.requireNonNull(seatReservationService);
    }

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {

        validateAccountDetails(accountId);
        validateTicketDetails(ticketTypeRequests);
        validateBusinessRules(ticketTypeRequests);

        int totalAmountInPence = calculateTotalAmountInPence(ticketTypeRequests);
        int totalSeatsToAllocate = calculateTotalSeatsToAllocate(ticketTypeRequests);

        ticketPaymentService.makePayment(accountId, totalAmountInPence);
        seatReservationService.reserveSeat(accountId, totalSeatsToAllocate);
    }



//   ------------- Helper Methods --------------

    private static void validateAccountDetails(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException();
        }
    }

    private static void validateTicketDetails(TicketTypeRequest[] ticketTypeRequests) {
        if (ticketTypeRequests == null || ticketTypeRequests.length == 0) {
            throw new InvalidPurchaseException();
        }

        Arrays.stream(ticketTypeRequests).forEach(request -> {
            if (request == null) {
                throw new InvalidPurchaseException();
            }
            if (request.type() == null) {
                throw new InvalidPurchaseException();
            }
            if (request.noOfTickets() < 0) {
                throw new InvalidPurchaseException();
            }

        });

        int totalTicketCount = Arrays.stream(ticketTypeRequests).mapToInt(TicketTypeRequest::noOfTickets).sum();

        if (totalTicketCount == 0) {
            throw new InvalidPurchaseException();
        }

        if (totalTicketCount > MAX_TICKETS) {
            throw new InvalidPurchaseException();
        }
    }

    private static void validateBusinessRules(TicketTypeRequest[] ticketTypeRequests) {

        if (Arrays.stream(ticketTypeRequests)
                .noneMatch(request -> request.type() == TicketTypeRequest.Type.ADULT && request.noOfTickets() > 0)) {
            throw new InvalidPurchaseException();
        }

    }

    private static int calculateTotalAmountInPence(TicketTypeRequest[] ticketTypeRequests) {
        return Arrays.stream(ticketTypeRequests)
                .mapToInt(request -> switch (request.type()) {
                    case ADULT -> request.noOfTickets() * ADULT_TICKET_PRICE_IN_PENCE;
                    case CHILD -> request.noOfTickets() * CHILD_TICKET_PRICE_IN_PENCE;
                    case INFANT -> 0;
                })
                .sum();
    }

    private static int calculateTotalSeatsToAllocate(TicketTypeRequest[] ticketTypeRequests) {
        return Arrays.stream(ticketTypeRequests)
                .filter(request -> request.type() != TicketTypeRequest.Type.INFANT)
                .mapToInt(TicketTypeRequest::noOfTickets)
                .sum();
    }

}