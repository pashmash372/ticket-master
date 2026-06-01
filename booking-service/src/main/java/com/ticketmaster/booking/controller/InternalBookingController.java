package com.ticketmaster.booking.controller;

import com.ticketmaster.booking.dto.PaymentCallbackRequest;
import com.ticketmaster.booking.service.BookingFinalizer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/v1/bookings")
@RequiredArgsConstructor
public class InternalBookingController {

    private final BookingFinalizer finalizer;

    @PostMapping("/payment-callback")
    public ResponseEntity<Map<String, String>> callback(@RequestBody @Valid PaymentCallbackRequest req) {
        finalizer.handlePaymentCallback(req);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}