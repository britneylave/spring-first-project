package com.britneylave.event;

import java.time.Instant;
import java.util.UUID;

public record BookingConfirmedEvent(
        String customerId,
        UUID bookingId,
        UUID slotId,
        Instant startAt
) {}
