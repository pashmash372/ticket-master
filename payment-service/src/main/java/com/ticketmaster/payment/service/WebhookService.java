package com.ticketmaster.payment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.payment.dto.BookingCallbackRequest;
import com.ticketmaster.payment.entity.Payment;
import com.ticketmaster.payment.entity.PaymentStatus;
import com.ticketmaster.payment.entity.ProcessedWebhook;
import com.ticketmaster.payment.repository.PaymentRepository;
import com.ticketmaster.payment.repository.ProcessedWebhookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final SignatureVerifier verifier;
    private final ObjectMapper objectMapper;
    private final PaymentRepository paymentRepo;
    private final ProcessedWebhookRepository webhookRepo;
    private final BookingCallbackClient bookingCallback;

    @Value("${app.provider.razorpay.provider-name}")
    private String provider;

    @Transactional
    public Map<String, Object> process(String rawBody, String signature) {
        if (!verifier.verify(rawBody, signature)) {
            throw new BusinessException("INVALID_SIGNATURE",
                    "Webhook signature mismatch", HttpStatus.UNAUTHORIZED);
        }

        JsonNode root;
        try { root = objectMapper.readTree(rawBody); }
        catch (Exception e) {
            throw new BusinessException("INVALID_PAYLOAD", "Malformed JSON", HttpStatus.BAD_REQUEST);
        }

        String providerEventId = textOrNull(root, "provider_event_id");
        if (providerEventId == null) {
            throw new BusinessException("MISSING_EVENT_ID",
                    "provider_event_id required", HttpStatus.BAD_REQUEST);
        }

        // Dedupe
        if (webhookRepo.existsByProviderAndProviderEventId(provider, providerEventId)) {
            log.info("Webhook {} already processed, skipping", providerEventId);
            return Map.of("status", "SUCCESS", "duplicate", true);
        }

        JsonNode entity = root.path("payload").path("payment").path("entity");
        String orderId   = textOrNull(entity, "order_id");
        String paymentId = textOrNull(entity, "id");
        String status    = textOrNull(entity, "status");
        if (orderId == null || status == null) {
            throw new BusinessException("INVALID_PAYLOAD",
                    "order_id and status required", HttpStatus.BAD_REQUEST);
        }

        Payment p = paymentRepo.findByProviderAndProviderOrderId(provider, orderId)
                .orElseThrow(() -> new BusinessException(
                        "PAYMENT_NOT_FOUND", "No payment for order " + orderId, HttpStatus.NOT_FOUND));

        PaymentStatus newStatus = mapStatus(status);
        p.setStatus(newStatus);
        if (paymentId != null) p.setProviderPaymentId(paymentId);
        paymentRepo.save(p);

        webhookRepo.save(ProcessedWebhook.builder()
                .provider(provider)
                .providerEventId(providerEventId)
                .paymentId(p.getId())
                .build());

        // Booking callback — fire only on terminal outcomes
        if (newStatus == PaymentStatus.SUCCESS || newStatus == PaymentStatus.FAILED) {
            bookingCallback.notifyPaymentOutcome(new BookingCallbackRequest(
                    p.getId(), p.getUserId(), p.getEventId(), p.getLockId(),
                    p.getAmountMinor(), p.getCurrency(), newStatus.name()));
        }

        return Map.of("status", "SUCCESS",
                      "paymentStatus", newStatus.name(),
                      "paymentId", p.getId().toString());
    }

    private PaymentStatus mapStatus(String providerStatus) {
        return switch (providerStatus.toLowerCase()) {
            case "captured", "authorized", "success" -> PaymentStatus.SUCCESS;
            case "failed", "error"                   -> PaymentStatus.FAILED;
            case "cancelled", "canceled"             -> PaymentStatus.CANCELLED;
            default                                  -> PaymentStatus.PROCESSING;
        };
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v == null || v.isNull() ? null : v.asText();
    }
}