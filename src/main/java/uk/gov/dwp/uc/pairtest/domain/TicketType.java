package uk.gov.dwp.uc.pairtest.domain;

public enum TicketType {
    ADULT(2500, 1),
    CHILD(1500, 1),
    INFANT(0, 0);

    private final int priceInPence;
    private final int seatsPerTicket;

    TicketType(int priceInPence, int seatsPerTicket) {
        this.priceInPence = priceInPence;
        this.seatsPerTicket = seatsPerTicket;
    }

    public int getPriceInPence() {
        return priceInPence;
    }
    public int getSeatsPerTicket() {
        return seatsPerTicket;
    }
}
