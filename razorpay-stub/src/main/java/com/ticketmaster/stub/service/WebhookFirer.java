package com.ticketmaster.stub.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookFirer {

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.webhook.target-url}")
    private String targetUrl;

    @Value("${app.webhook.secret}")
    private String secret;

    @Value("${app.webhook.delay-ms}")
    private long delayMs;

    public void fire(String orderId, String paymentId, String status) {
        new Thread(() -> {
            try {
                Thread.sleep(delayMs);
                String eventType = "captured".equalsIgnoreCase(status) ? "payment.captured" : "payment.failed";
                Map<String, Object> entity = new LinkedHashMap<>();
                entity.put("id", paymentId);
                entity.put("order_id", orderId);
                entity.put("status", status);

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("event", eventType);
                payload.put("provider_event_id", "evt_" + UUID.randomUUID());
                payload.put("created_at", Instant.now().getEpochSecond());
                payload.put("payload", Map.of("payment", Map.of("entity", entity)));

                String body = objectMapper.writeValueAsString(payload);
                String signature = hmacSha256(body, secret);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("X-Razorpay-Signature", signature);

                restTemplate.postForEntity(targetUrl, new HttpEntity<>(body, headers), String.class);
                log.info("Webhook fired: order={} payment={} status={}", orderId, paymentId, status);
            } catch (Exception e) {
                log.error("Webhook firing failed", e);
            }
        }).start();
    }

    private String hmacSha256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }
}