package uk.gov.dwp.uc.pairtest;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import java.util.Arrays;

public class TicketServiceImpl implements TicketService {
    /**
     * Should only have private methods other than the one below.
     */

    private static final int MAX_TICKETS = 25;

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {

        validateAccountDetails(accountId);
        validateTicketDetails(ticketTypeRequests);
        validateBusinessRules(ticketTypeRequests);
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
            if (request.getTicketType() == null) {
                throw new InvalidPurchaseException();
            }
            if (request.getNoOfTickets() < 0) {
                throw new InvalidPurchaseException();
            }

        });

        int totalTicketCount = Arrays.stream(ticketTypeRequests).mapToInt(TicketTypeRequest::getNoOfTickets).sum();

        if (totalTicketCount == 0) {
            throw new InvalidPurchaseException();
        }

        if (totalTicketCount > MAX_TICKETS) {
            throw new InvalidPurchaseException();
        }
    }

    private static void validateBusinessRules(TicketTypeRequest[] ticketTypeRequests) {

        if (Arrays.stream(ticketTypeRequests)
                .noneMatch(request -> request.getTicketType() == TicketTypeRequest.Type.ADULT && request.getNoOfTickets() > 0)) {
            throw new InvalidPurchaseException();
        }

    }

}