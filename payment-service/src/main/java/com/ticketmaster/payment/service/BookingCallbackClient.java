package com.ticketmaster.payment.service;

import com.ticketmaster.payment.dto.BookingCallbackRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingCallbackClient {

    private final RestTemplate restTemplate;

    @Value("${app.booking.base-url}")
    private String bookingBaseUrl;

    @Value("${app.internal.token}")
    private String internalToken;

    public void notifyPaymentOutcome(BookingCallbackRequest req) {
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.set("X-Internal-Token", internalToken);
            restTemplate.postForEntity(
                    bookingBaseUrl + "/internal/v1/bookings/payment-callback",
                    new HttpEntity<>(req, h), String.class);
            log.info("Booking callback delivered for paymentId={}", req.paymentId());
        } catch (Exception e) {
            // Don't fail the webhook on callback failure. Booking-service will reconcile via
            // its own fulfillment_requests record on retry, and the webhook is already recorded.
            log.error("Booking callback failed (will be retried by webhook re-delivery): {}", e.getMessage());
            throw e;
        }
    }
}