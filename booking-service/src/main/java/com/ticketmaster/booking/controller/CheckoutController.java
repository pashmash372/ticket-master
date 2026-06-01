package com.ticketmaster.booking.controller;

import com.ticketmaster.booking.dto.CheckoutRequest;
import com.ticketmaster.booking.dto.CheckoutResponse;
import com.ticketmaster.booking.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(
            @AuthenticationPrincipal UUID userId,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody @Valid CheckoutRequest req) {
        return ResponseEntity.ok(checkoutService.checkout(userId, req, key));
    }
}