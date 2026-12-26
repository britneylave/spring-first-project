package com.britneylave.event;

import java.time.Instant;
import java.util.UUID;

public record BookingRescheduledEvent(
        String customerId,
        UUID bookingId,
        Instant startAt
) {}
