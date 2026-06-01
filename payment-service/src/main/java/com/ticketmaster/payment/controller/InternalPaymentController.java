package com.ticketmaster.payment.controller;

import com.ticketmaster.payment.dto.InitiatePaymentRequest;
import com.ticketmaster.payment.dto.InitiatePaymentResponse;
import com.ticketmaster.payment.service.PaymentService;
import com.ticketmaster.payment.service.WebhookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/internal/v1/payments")
@RequiredArgsConstructor
public class InternalPaymentController {

    private final PaymentService paymentService;
    private final WebhookService webhookService;

    @PostMapping("/initiate")
    public ResponseEntity<InitiatePaymentResponse> initiate(
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody @Valid InitiatePaymentRequest req) {
        return ResponseEntity.ok(paymentService.initiate(key, req));
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> webhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            HttpServletRequest req) throws Exception {
        // Read raw body for HMAC verification (Spring would otherwise parse it)
        String rawBody;
        try (BufferedReader r = req.getReader()) {
            rawBody = r.lines().collect(Collectors.joining("\n"));
        }
        return ResponseEntity.ok(webhookService.process(rawBody, signature));
    }
}