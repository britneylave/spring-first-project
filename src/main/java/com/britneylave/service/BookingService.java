package com.britneylave.service;

import com.britneylave.api.SlotDtos.BookSlotRequest;
import com.britneylave.api.SlotDtos.BookingResponse;
import com.britneylave.client.CustomerClient;
import com.britneylave.client.NotificationClient;
import com.britneylave.client.OrderClient;
import com.britneylave.event.BookingConfirmedEvent;
import com.britneylave.event.BookingRescheduledEvent;
import com.britneylave.repository.BookingRepository;
import com.britneylave.repository.SlotRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.UUID;

@Service
public class BookingService {

    private final ApplicationEventPublisher eventPublisher;
    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;
    private final OrderClient orderClient;
    private final Clock clock;

    public BookingService(
            ApplicationEventPublisher eventPublisher,
            BookingRepository bookingRepository,
            SlotRepository slotRepository,
            OrderClient orderClient,
            Clock clock) {
        this.eventPublisher = eventPublisher;
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
        this.orderClient = orderClient;
        this.clock = clock;
    }

    @Transactional
    public BookingResponse bookSlot(String customerId, BookSlotRequest request) {
        // prReviewHere
        var order = orderClient.findById(request.orderId()).orElseThrow(
                () -> new IllegalArgumentException("Order not found"));

        if (!order.customerId().equals(customerId)) {
            throw new IllegalArgumentException("Order does not belong to customer");
        }

        if (bookingRepository.findActiveByOrderId(request.orderId()).isPresent()) {
            throw new IllegalArgumentException("Order already has an active booking");
        }

        var slot = slotRepository.findById(request.slotId())
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (slot.getRemainingCapacity() <= 0) {
            throw new IllegalArgumentException("Slot is full");
        }

        // prReviewHere: check warehouse code
        if (!order.warehouseCode().equals(slot.getWarehouseCode())) {
            throw new IllegalArgumentException("Invalid chosen regional");
        }

        // prReviewHere
        if (!slot.getStartAt().toInstant().minus(Duration.ofHours(2)).isAfter(Instant.now(clock))) {
            throw new IllegalArgumentException("Past cutoff");
        }

        // prReviewHere: update on where
        slot = slotRepository.updateCapacity(request.slotId(), false);

        // prReviewHere: remove double generated bookingId
        BookingResponse resp = bookingRepository.insert(customerId, request.orderId(), slot.getSlotId(), slot.getStartAt().toInstant(), slot.getEndAt().toInstant());

        // prReviewHere: change send notif to publish event to reduce locking time in db
        eventPublisher.publishEvent(new BookingConfirmedEvent(
                customerId, resp.bookingId(), slot.getSlotId(), slot.getStartAt().toInstant()
        ));

        return resp;
    }

    @Transactional
    public BookingResponse rescheduleBooking(String customerId, UUID bookingId, UUID newSlotId) {
        var booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        // prReviewHere: validate old and new slot
        if (newSlotId.equals(booking.slotId())) {
            throw new IllegalArgumentException("Pick a different slot");
        }

        if (!"ACTIVE".equals(booking.state())) {
            throw new IllegalArgumentException("Booking is not active");
        }

        // prReviewHere: check booking's owner
        if(!customerId.equals(booking.customerId())) {
            throw new IllegalArgumentException("Booking does not belong to customer");
        }

        var oldSlot = slotRepository.findById(booking.slotId()).orElseThrow(
                () -> new IllegalArgumentException("Old slot not found")
        );
        var newSlot = slotRepository.findById(newSlotId).orElseThrow(
                () -> new IllegalArgumentException("New slot not found")
        );

        // prReviewHere: check cutoff time (latest >2 hours before the slot's start)
        if (!newSlot.getStartAt().toInstant().minus(Duration.ofHours(2)).isAfter(Instant.now(clock))) {
            throw new IllegalArgumentException("Past cutoff");
        }

        // prReviewHere: validate warehouse code
        if (!oldSlot.getWarehouseCode().equals(newSlot.getWarehouseCode())) {
            throw new IllegalArgumentException("Invalid chosen regional");
        }

        // prReviewHere: prevent deadlock
        if(oldSlot.getSlotId().compareTo(newSlotId) < 0) {
            slotRepository.updateCapacity(oldSlot.getSlotId(), true);
            slotRepository.updateCapacity(newSlot.getSlotId(), false);
        } else {
            slotRepository.updateCapacity(newSlot.getSlotId(), false);
            slotRepository.updateCapacity(oldSlot.getSlotId(), true);
        }
        bookingRepository.updateSlot(bookingId, newSlotId);

        // prReviewHere: change send notif to publish event to reduce locking time in db
        eventPublisher.publishEvent(new BookingRescheduledEvent(
                customerId, booking.bookingId(), newSlot.getStartAt().toInstant()
        ));

        return new BookingResponse(
                bookingId,
                customerId,
                booking.orderId(),
                newSlotId,
                "ACTIVE",
                newSlot.getStartAt().toInstant(),
                newSlot.getEndAt().toInstant()
        );
    }
}
