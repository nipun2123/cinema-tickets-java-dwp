package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketType;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class TicketServiceImpl implements TicketService {
    /**
     * Should only have private methods other than the one below.
     */

    private static final int MAX_TICKETS_PER_PURCHASE = 25;

    private final TicketPaymentService ticketPaymentService;
    private final SeatReservationService seatReservationService;

    public TicketServiceImpl(TicketPaymentService ticketPaymentService, SeatReservationService seatReservationService) {
        this.ticketPaymentService = Objects.requireNonNull(ticketPaymentService);
        this.seatReservationService = Objects.requireNonNull(seatReservationService);
    }

    /**
     * Processes the purchase of tickets by validating the input, applying business rules,
     * calculating the total cost and seats, and interacting with external services for payment
     * and seat reservation.
     *
     * @param accountId          the ID of the account making the purchase
     * @param ticketTypeRequests the array of ticket type requests
     * @throws InvalidPurchaseException if any validation or business rule is violated
     */
    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {

        // validate the accountId
        validateAccountDetails(accountId);

        // validate the ticketTypeRequests and aggregate counts into a map
        Map<TicketType, Integer> ticketCountMap = validateAndAggregateTicketDetails(ticketTypeRequests);

        // validate business rules
        validateBusinessRules(ticketCountMap);

        // calculate total amount and seats to allocate
        int totalAmountInPence = calculateTotalAmountInPence(ticketCountMap);
        int totalSeatsToAllocate = calculateTotalSeatsToAllocate(ticketCountMap);

        // interact with external services to make payment and reserve seats
        ticketPaymentService.makePayment(accountId, totalAmountInPence);
        seatReservationService.reserveSeat(accountId, totalSeatsToAllocate);
    }



//   ------------- Helper Methods --------------

    /**
     * Validates the account ID to ensure it is not null and is greater than 0.
     *
     * @param accountId the account ID to validate
     * @throws InvalidPurchaseException if the account ID is null or less than or equal to 0
     */
    private static void validateAccountDetails(Long accountId) {

        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException("Invalid accountId");
        }
    }

    /**
     * Validates the ticket type requests and aggregates the counts for each ticket type.
     *
     * @param ticketTypeRequests the array of TicketTypeRequest objects
     * @return a map with TicketType as keys and their aggregated counts as values
     * @throws InvalidPurchaseException if any validation rule is violated
     */
    private static Map<TicketType, Integer> validateAndAggregateTicketDetails(TicketTypeRequest[] ticketTypeRequests) {

        if (ticketTypeRequests == null || ticketTypeRequests.length == 0) {
            throw new InvalidPurchaseException("At least one TicketTypeRequest must be provided");
        }

        Map<TicketType, Integer> ticketCountMap = new EnumMap<>(TicketType.class);

        int totalTicketCount = 0;

        for (int i = 0; i < ticketTypeRequests.length; i++) {
            TicketTypeRequest request = ticketTypeRequests[i];

            if (request == null) {
                throw new InvalidPurchaseException("TicketTypeRequest at index " + i + " must not be null");
            }
            if (request.type() == null) {
                throw new InvalidPurchaseException("TicketTypeRequest at index " + i + " has null TicketType");
            }

            int noOfTickets = request.noOfTickets();

            if (noOfTickets < 0) {
                throw new InvalidPurchaseException("TicketTypeRequest at index " + i + " has negative noOfTickets");
            }

            if (noOfTickets == 0){
                continue; // Skip processing for zero ticket requests
            }

            ticketCountMap.merge(request.type(), noOfTickets, Integer::sum);

            totalTicketCount += noOfTickets;

            if (totalTicketCount > MAX_TICKETS_PER_PURCHASE) {
                throw new InvalidPurchaseException("Cannot purchase more than " + MAX_TICKETS_PER_PURCHASE + " tickets");
            }
        }

        if (totalTicketCount == 0) {
            throw new InvalidPurchaseException("At least one ticket must be purchased");
        }

        return ticketCountMap;
    }

    /**
     * Validates the business rules for ticket purchases.
     * Ensures that child and infant tickets cannot be purchased without at least one adult ticket.
     *
     * @param ticketCountMap a map containing the count of tickets for each TicketType
     * @throws InvalidPurchaseException if the business rules are violated
     */
    private static void validateBusinessRules(Map<TicketType, Integer> ticketCountMap) {

        int adultTickets = ticketCountMap.getOrDefault(TicketType.ADULT, 0);
        int childTickets = ticketCountMap.getOrDefault(TicketType.CHILD, 0);
        int infantTickets = ticketCountMap.getOrDefault(TicketType.INFANT, 0);

        if (adultTickets == 0 && (childTickets > 0 || infantTickets > 0)) {
            throw new InvalidPurchaseException("Child and Infant tickets cannot be purchased without at least one Adult ticket");
        }
    }


    /**
     * Calculates the total amount in pence based on the ticket count map.
     * Multiplies the number of tickets for each ticket type by the price per ticket
     * and sums up the results.
     *
     * @param ticketCountMap a map containing the count of tickets for each TicketType
     * @return the total amount in pence
     * @throws ArithmeticException if the calculated sum exceeds the range of an int
     */
    private static int calculateTotalAmountInPence(Map<TicketType, Integer> ticketCountMap) {

        // Totals are accumulated in long and used Math.toIntExact to fails fast if future changes exceed int range
        long sum = ticketCountMap.entrySet().stream()
                .mapToLong(entry -> (long) entry.getValue() * entry.getKey().priceInPence())
                .sum();

        return Math.toIntExact(sum);
    }

    /**
     * Calculates the total number of seats to allocate based on the ticket count map.
     * Multiplies the number of tickets for each ticket type by the seats per ticket
     * and sums up the results.
     *
     * @param ticketCountMap a map containing the count of tickets for each TicketType
     * @return the total number of seats to allocate
     * @throws ArithmeticException if the calculated sum exceeds the range of an int
     */
    private static int calculateTotalSeatsToAllocate(Map<TicketType, Integer> ticketCountMap) {

        // Totals are accumulated in long and used Math.toIntExact to fails fast if future changes exceed int range
        long sum = ticketCountMap.entrySet().stream()
                .mapToLong(entry -> (long) entry.getValue() * entry.getKey().seatsPerTicket())
                .sum();

        return Math.toIntExact(sum);
    }

}

