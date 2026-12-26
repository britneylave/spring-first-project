package com.britneylave.client;

import java.time.Instant;
import java.util.UUID;

public interface NotificationClient {
    void sendBookingConfirmation(String customerEmail, UUID bookingId, UUID slotId, Instant startAt);

    void sendBookingRescheduled(String customerEmail, UUID bookingId, Instant newStartAt);
}
