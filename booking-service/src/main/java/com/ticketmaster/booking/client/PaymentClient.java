package com.ticketmaster.booking.client;

import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentClient {

    private final RestTemplate restTemplate;

    @Value("${app.payment.base-url}")
    private String baseUrl;

    @Value("${app.internal.token}")
    private String internalToken;

    public InitiateResult initiate(UUID userId, UUID eventId, UUID lockId,
                                   long amountMinor, String currency, String idempotencyKey) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("X-Internal-Token", internalToken);
        if (idempotencyKey != null) h.set("Idempotency-Key", idempotencyKey);
        Map<String, Object> body = Map.of(
                "userId", userId, "eventId", eventId, "lockId", lockId,
                "amountMinor", amountMinor, "currency", currency);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = restTemplate.postForObject(
                    baseUrl + "/internal/v1/payments/initiate",
                    new HttpEntity<>(body, h), Map.class);
            return new InitiateResult(
                    UUID.fromString((String) resp.get("paymentId")),
                    (String) resp.get("providerOrderId"),
                    ((Number) resp.get("amountMinor")).longValue(),
                    (String) resp.get("currency"),
                    (String) resp.get("status"));
        } catch (HttpStatusCodeException e) {
            log.error("Payment initiate failed: {}", e.getResponseBodyAsString());
            throw new BusinessException("PAYMENT_INIT_FAILED",
                    "Payment initiation failed: " + e.getResponseBodyAsString(),
                    HttpStatus.BAD_GATEWAY);
        }
    }

    public record InitiateResult(UUID paymentId, String providerOrderId,
                                 long amountMinor, String currency, String status) {}
}