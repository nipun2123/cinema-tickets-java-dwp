package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketType;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class TicketServiceImpl implements TicketService {
    /**
     * Should only have private methods other than the one below.
     */

    private static final int MAX_TICKETS = 25;

    private final TicketPaymentService ticketPaymentService;
    private final SeatReservationService seatReservationService;

    public TicketServiceImpl(TicketPaymentService ticketPaymentService, SeatReservationService seatReservationService) {
        this.ticketPaymentService = Objects.requireNonNull(ticketPaymentService);
        this.seatReservationService = Objects.requireNonNull(seatReservationService);
    }

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {

        validateAccountDetails(accountId);

        Map<TicketType, Integer> ticketCountMap = validateAndAggregateTicketDetails(ticketTypeRequests);

        validateBusinessRules(ticketCountMap);

        int totalAmountInPence = calculateTotalAmountInPence(ticketCountMap);
        int totalSeatsToAllocate = calculateTotalSeatsToAllocate(ticketCountMap);

        ticketPaymentService.makePayment(accountId, totalAmountInPence);
        seatReservationService.reserveSeat(accountId, totalSeatsToAllocate);
    }



//   ------------- Helper Methods --------------

    private static void validateAccountDetails(Long accountId) {
        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException();
        }
    }

    private static Map<TicketType, Integer> validateAndAggregateTicketDetails(TicketTypeRequest[] ticketTypeRequests) {
        if (ticketTypeRequests == null || ticketTypeRequests.length == 0) {
            throw new InvalidPurchaseException();
        }

        Map<TicketType, Integer> ticketCountMap = new EnumMap<>(TicketType.class);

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

            if(request.noOfTickets() != 0){
                ticketCountMap.merge(request.type(), request.noOfTickets(), Integer::sum);
            }

        });

        int totalTicketCount = ticketCountMap.values().stream().mapToInt(Integer::intValue).sum();

        if (totalTicketCount == 0) {
            throw new InvalidPurchaseException();
        }

        if (totalTicketCount > MAX_TICKETS) {
            throw new InvalidPurchaseException();
        }

        return ticketCountMap;
    }


    private static void validateBusinessRules(Map<TicketType, Integer> ticketCountMap) {

        int adultTickets = ticketCountMap.getOrDefault(TicketType.ADULT, 0);
        int childTickets = ticketCountMap.getOrDefault(TicketType.CHILD, 0);
        int infantTickets = ticketCountMap.getOrDefault(TicketType.INFANT, 0);

        if (adultTickets == 0 && (childTickets > 0 || infantTickets > 0)) {
            throw new InvalidPurchaseException();
        }
    }

    private static int calculateTotalAmountInPence(Map<TicketType, Integer> ticketCountMap) {

        return ticketCountMap.entrySet().stream()
                .mapToInt(entry -> entry.getValue() * entry.getKey().getPriceInPence())
                .sum();
    }

    private static int calculateTotalSeatsToAllocate(Map<TicketType, Integer> ticketCountMap) {

        return ticketCountMap.entrySet().stream()
                .mapToInt(entry -> entry.getValue() * entry.getKey().getSeatsPerTicket())
                .sum();
    }

}

