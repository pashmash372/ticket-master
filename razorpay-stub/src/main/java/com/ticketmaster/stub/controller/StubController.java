package com.ticketmaster.stub.controller;

import com.ticketmaster.stub.dto.*;
import com.ticketmaster.stub.service.WebhookFirer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class StubController {

    private final WebhookFirer firer;

    @PostMapping("/v1/orders")
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest req) {
        String orderId = "order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        return ResponseEntity.ok(new OrderResponse(
                orderId, req.amount(), req.currency(), req.receipt(), "created"));
    }

    /**
     * Test helper: fire a webhook back to payment-service.
     * In real Razorpay, this happens automatically after a customer pays.
     * For E2E we trigger it explicitly.
     */
    @PostMapping("/test/fire-webhook")
    public ResponseEntity<String> fireWebhook(@RequestBody FireWebhookRequest req) {
        String paymentId = req.paymentId() != null ? req.paymentId()
                : "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        firer.fire(req.orderId(), paymentId, req.status());
        return ResponseEntity.ok("webhook_scheduled paymentId=" + paymentId);
    }
}