# Cinema Tickets (Java 21)
A clean, TDD-driven implementation of `TicketService` for the cinema tickets exercise.

## Requirements
- **Java:** 21
- **Build:** Maven
- **Test:** JUnit 5, Mockito

## What it does
Implements `purchaseTickets(accountId, TicketTypeRequest...)` method to:
- Validate input and business rules
- Calculate **payment (in pence)** and **seats to reserve**
- Call external services:
    - `TicketPaymentService.makePayment(accountId, amountInPence)`
    - `SeatReservationService.reserveSeat(accountId, seats)`

## Business rules
- Ticket types: **ADULT (£25)**, **CHILD (£15)**, **INFANT (£0)**
- **Max 25** tickets per purchase
- **INFANT** does **not** pay for ticket
- **INFANT** does **not** get a seat
- **CHILD/INFANT** cannot be purchased **without at least one ADULT**

## Assumptions
- Any `accountId` **greater than zero** is considered a **valid** account.
- The external providers — `TicketPaymentService` and `SeatReservationService` — are reliable and **always succeed once invoked**.
- `TicketPaymentService` expects the **total amount in pence (minor units)**; for example, **£55.00 → 5500**.
- No adult-to-infant ratio is enforced: a purchase is **still valid even if the number of INFANT tickets exceeds the number of ADULT tickets**.

## Design overview
- **Immutable input:** `TicketTypeRequest` is a Java **record**, validating non-null `type` and non-negative `noOfTickets`.
- **Single source of truth:** `TicketType` **enum** defines `priceInPence` and `seatsPerTicket`.
- **Clarity of flow:** `validate → aggregate → validate rules → calculate → call services` — side effects occur **only after** all validations pass.
- **Aggregation:** single pass using `EnumMap<TicketType, Integer>` (merges duplicates; ignores zero-count lines) — creates a single source of truth for counts, avoids repeated scans, and makes adding new ticket types straightforward.
- **Validation (fail-fast):** rejects null arrays/elements, null types, negative counts, zero total tickets, totals **> 25**, and any CHILD/INFANT tickets without at least one ADULT.
- **Money (pence):** all amounts are in **pence** to avoid rounding issues in the future; totals use integer math (accumulate in `long`, convert with `Math.toIntExact`).

## Build & test
```bash
# run unit tests
mvn clean verify

# or, if using the maven wrapper
./mvnw clean verify
```
## Test coverage
- **Invalid inputs**
  - Invalid `accountId` (≤ 0 or null)
  - Null/empty request array
  - Null request elements
  - Negative ticket counts
  - All ticket counts are zero

- **Rule violations**
  - Total tickets **> 25**
  - CHILD or INFANT tickets present **without at least one ADULT**

- **Happy paths**
  - Adults only
  - Adult + Child
  - Adult + Infant
  - Adult + Child + Infant
  - Boundary at **25** total tickets
  - Duplicate lines aggregated correctly

- **Interactions**
  - On valid requests: **exactly one** payment and **exactly one** seat reservation
  - On invalid requests: **no interactions** with external services

