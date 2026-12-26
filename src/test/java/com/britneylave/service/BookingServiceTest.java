package com.britneylave.service;

import com.britneylave.api.SlotDtos.BookSlotRequest;
import com.britneylave.client.CustomerClient;
import com.britneylave.client.NotificationClient;
import com.britneylave.client.OrderClient;
import com.britneylave.jooq.tables.records.SlotsRecord;
import com.britneylave.repository.BookingRepository;
import com.britneylave.repository.SlotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.*;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private BookingRepository bookingRepository;
    @Mock private SlotRepository slotRepository;
    @Mock private OrderClient orderClient;
    @Mock private CustomerClient customerClient;
    @Mock private NotificationClient notificationClient;

    @InjectMocks private BookingService bookingService;

    @Test
    void bookSlot_success() {
        var orderId = UUID.randomUUID();
        var slotId = UUID.randomUUID();
        var customerId = "cust-1";
        var customerEmail = "cust@gmail.com";

        when(orderClient.findById(orderId)).thenReturn(Optional.of(new OrderClient.OrderSummary(orderId, customerId, "NL-AMS", "CONFIRMED")));
        when(bookingRepository.findActiveByOrderId(orderId)).thenReturn(Optional.empty());
        var slot = new SlotsRecord();
        slot.setSlotId(slotId);
        slot.setRemainingCapacity(5);
        slot.setStartAt(OffsetDateTime.now().plusHours(10));
        slot.setEndAt(OffsetDateTime.now().plusHours(12));
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(slot));
        when(customerClient.findById(customerId)).thenReturn(new CustomerClient.CustomerProfile(customerId, "a@b.com"));

        var res = bookingService.bookSlot(customerId, new BookSlotRequest(orderId, slotId));

        assertThat(res.state()).isEqualTo("ACTIVE");
        verify(slotRepository).updateCapacity(slotId, false);
        verify(notificationClient).sendBookingConfirmation(customerEmail, res.bookingId(), slot.getSlotId(), slot.getStartAt().toInstant());
        verifyNoMoreInteractions(orderClient, bookingRepository, slotRepository, customerClient, notificationClient);
    }

    @Test
    void bookSlot_atExactCutoff_throws() {
        var orderId = UUID.randomUUID();
        var slotId = UUID.randomUUID();
        var customerId = "cust-1";

        Instant now = Instant.parse("2026-12-25T12:00:00Z");
        Clock fixedClock = Clock.fixed(now, ZoneOffset.UTC);
        BookingService serviceWithFixedClock = new BookingService(
                eventPublisher,
                bookingRepository,
                slotRepository,
                orderClient,
                customerClient,
                notificationClient,
                fixedClock
        );

        when(orderClient.findById(orderId))
                .thenReturn(Optional.of(new OrderClient.OrderSummary(orderId, customerId, "NL-AMS", "CONFIRMED")));
        when(bookingRepository.findActiveByOrderId(orderId)).thenReturn(Optional.empty());

        var slot = new SlotsRecord();
        slot.setSlotId(slotId);
        slot.setRemainingCapacity(5);
        // Exactly 2 hours after `now` -> cutoff == now -> should be rejected
        slot.setStartAt(OffsetDateTime.ofInstant(now.plus(Duration.ofHours(2)), ZoneOffset.UTC));
        slot.setEndAt(OffsetDateTime.ofInstant(now.plus(Duration.ofHours(4)), ZoneOffset.UTC));
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> serviceWithFixedClock.bookSlot(customerId, new BookSlotRequest(orderId, slotId)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Past cutoff");
    }
}
