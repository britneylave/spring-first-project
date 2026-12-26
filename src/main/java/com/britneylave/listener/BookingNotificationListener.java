package com.britneylave.listener;

import com.britneylave.client.CustomerClient;
import com.britneylave.client.NotificationClient;
import com.britneylave.event.BookingConfirmedEvent;
import com.britneylave.event.BookingRescheduledEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookingNotificationListener {

    private final NotificationClient notificationClient;
    private final CustomerClient customerClient;

    public BookingNotificationListener(NotificationClient notificationClient, CustomerClient customerClient) {
        this.notificationClient = notificationClient;
        this.customerClient = customerClient;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingConfirmed(BookingConfirmedEvent event) {
        var customer = customerClient.findById(event.customerId());
        notificationClient.sendBookingConfirmation(
                customer.email(),
                event.bookingId(),
                event.slotId(),
                event.startAt()
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBookingRescheduled(BookingRescheduledEvent event) {
        var customer = customerClient.findById(event.customerId());
        notificationClient.sendBookingRescheduled(
                customer.email(),
                event.bookingId(),
                event.startAt()
        );
    }
}
