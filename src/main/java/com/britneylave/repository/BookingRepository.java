package com.britneylave.repository;

import com.britneylave.api.SlotDtos.BookingResponse;
import com.britneylave.domain.BookingState;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static com.britneylave.jooq.tables.Bookings.BOOKINGS;

@Repository
public class BookingRepository {

    private final DSLContext dsl;

    public BookingRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public void updateSlot(UUID bookingId, UUID newSlotId) {
        int count = dsl.update(BOOKINGS)
                .set(BOOKINGS.SLOT_ID, newSlotId)
                .where(BOOKINGS.BOOKING_ID.eq(bookingId))
                .and(BOOKINGS.STATE.eq(BookingState.ACTIVE.name()))
                .execute();
        if(count == 0) {
            throw new IllegalStateException("Failed to update slot [" + newSlotId + "] for booking: " + bookingId);
        }
    }

    public BookingResponse insert(String customerId, UUID orderId, UUID slotId, Instant startAt, Instant endAt) {
        UUID bookingId = UUID.randomUUID();
        OffsetDateTime startAtUtc = startAt.atOffset(ZoneOffset.UTC);
        OffsetDateTime endAtUtc = endAt.atOffset(ZoneOffset.UTC);

        int count = dsl.insertInto(BOOKINGS)
                .set(BOOKINGS.BOOKING_ID, bookingId)
                .set(BOOKINGS.CUSTOMER_ID, customerId)
                .set(BOOKINGS.ORDER_ID, orderId)
                .set(BOOKINGS.SLOT_ID, slotId)
                .set(BOOKINGS.STATE, BookingState.ACTIVE.name())
                .set(BOOKINGS.START_AT, startAtUtc)
                .set(BOOKINGS.END_AT, endAtUtc)
                .execute();

        if(count == 0) {
            throw new IllegalStateException("Failed to insert booking order id: " + orderId);
        }

        return new BookingResponse(
                bookingId,
                customerId,
                orderId,
                slotId,
                BookingState.ACTIVE.name(),
                startAt,
                endAt
        );
    }

    public Optional<BookingResponse> findById(UUID bookingId) {
        return dsl.selectFrom(BOOKINGS)
                .where(BOOKINGS.BOOKING_ID.eq(bookingId))
                .fetchOptional(r -> new BookingResponse(
                        r.get(BOOKINGS.BOOKING_ID),
                        r.get(BOOKINGS.CUSTOMER_ID),
                        r.get(BOOKINGS.ORDER_ID),
                        r.get(BOOKINGS.SLOT_ID),
                        r.get(BOOKINGS.STATE),
                        r.get(BOOKINGS.START_AT).toInstant(),
                        r.get(BOOKINGS.END_AT).toInstant()
                ));
    }

    public Optional<BookingResponse> findActiveByOrderId(UUID orderId) {
        return dsl.selectFrom(BOOKINGS)
                .where(BOOKINGS.ORDER_ID.eq(orderId))
                .and(BOOKINGS.STATE.eq(BookingState.ACTIVE.name()))
                .fetchOptional(r -> new BookingResponse(
                        r.get(BOOKINGS.BOOKING_ID),
                        r.get(BOOKINGS.CUSTOMER_ID),
                        r.get(BOOKINGS.ORDER_ID),
                        r.get(BOOKINGS.SLOT_ID),
                        r.get(BOOKINGS.STATE),
                        r.get(BOOKINGS.START_AT).toInstant(),
                        r.get(BOOKINGS.END_AT).toInstant()
                ));
    }

    public int updateState(UUID bookingId, BookingState expectedCurrentState, BookingState newState) {
        return dsl.update(BOOKINGS)
                .set(BOOKINGS.STATE, newState.name())
                .where(BOOKINGS.BOOKING_ID.eq(bookingId))
                .and(BOOKINGS.STATE.eq(expectedCurrentState.name()))
                .execute();
    }
}
