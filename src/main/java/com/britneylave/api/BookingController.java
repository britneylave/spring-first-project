package com.britneylave.api;

import com.britneylave.api.SlotDtos.BookSlotRequest;
import com.britneylave.api.SlotDtos.BookingResponse;
import com.britneylave.api.SlotDtos.RescheduleBookingRequest;
import com.britneylave.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> book(
            @RequestBody BookSlotRequest request,
            Principal principal) {
        BookingResponse response = bookingService.bookSlot(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> reschedule(
            @PathVariable("id") UUID bookingId,
            @Valid @RequestBody RescheduleBookingRequest request,
            Principal principal) {
        BookingResponse response = bookingService.rescheduleBooking(principal.getName(), bookingId, request.newSlotId());
        return ResponseEntity.ok(response);
    }
}
