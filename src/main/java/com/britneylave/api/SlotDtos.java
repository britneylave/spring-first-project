package com.britneylave.api;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public final class SlotDtos {
    private SlotDtos() {}

    public record SlotResponse(
            UUID slotId,
            String postcode,
            Instant startAt,
            Instant endAt,
            int remainingCapacity,
            String estimatedArrivalWindow
    ) {}

    public record BookSlotRequest(
            @NotNull UUID orderId,
            @NotNull UUID slotId
    ) {}

    public record RescheduleBookingRequest(
            @NotNull UUID newSlotId
    ) {}

    public record BookingResponse(
            UUID bookingId,
            String customerId,
            UUID orderId,
            UUID slotId,
            String state,
            Instant startAt,
            Instant endAt
    ) {}
}
