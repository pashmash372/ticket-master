package com.ticketmaster.booking.client;

import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpMethod;

@Component
@RequiredArgsConstructor
@Slf4j
public class AllocationClient {

    private final RestTemplate restTemplate;

    @Value("${app.allocation.base-url}")
    private String baseUrl;

    @Value("${app.internal.token}")
    private String internalToken;

    public LockResult lockSeats(UUID eventId, UUID userId, List<UUID> venueSeatIds, String idempotencyKey) {
        HttpHeaders h = headers();
        if (idempotencyKey != null) h.set("Idempotency-Key", idempotencyKey);
        Map<String, Object> body = Map.of("userId", userId, "venueSeatIds", venueSeatIds);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = restTemplate.postForObject(
                    baseUrl + "/internal/seats/" + eventId + "/locks",
                    new HttpEntity<>(body, h), Map.class);
            return parseLockResponse(resp);
        } catch (HttpStatusCodeException e) {
            log.error("Lock failed: {}", e.getResponseBodyAsString());
            throw new BusinessException("LOCK_FAILED",
                    "Could not lock seats: " + e.getResponseBodyAsString(),
                    HttpStatus.CONFLICT);
        }
    }

    public void confirmSeats(UUID lockId, UUID bookingId, String idempotencyKey) {
        HttpHeaders h = headers();
        if (idempotencyKey != null) h.set("Idempotency-Key", idempotencyKey);
        Map<String, Object> body = Map.of("lockId", lockId, "bookingId", bookingId);
        try {
            restTemplate.postForObject(baseUrl + "/internal/seats/confirm",
                    new HttpEntity<>(body, h), Map.class);
        } catch (HttpStatusCodeException e) {
            log.error("Confirm failed: {}", e.getResponseBodyAsString());
            throw new BusinessException("CONFIRM_FAILED",
                    "Could not confirm seats: " + e.getResponseBodyAsString(),
                    HttpStatusCode.valueOf(e.getStatusCode().value()).is4xxClientError()
                            ? HttpStatus.CONFLICT : HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void releaseSeats(UUID lockId, String idempotencyKey) {
        HttpHeaders h = headers();
        if (idempotencyKey != null) h.set("Idempotency-Key", idempotencyKey);
        try {
            restTemplate.postForObject(baseUrl + "/internal/seats/release",
                    new HttpEntity<>(Map.of("lockId", lockId), h), Map.class);
        } catch (HttpStatusCodeException e) {
            log.warn("Release failed (non-fatal): {}", e.getResponseBodyAsString());
        }
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("X-Internal-Token", internalToken);
        return h;
    }

    @SuppressWarnings("unchecked")
    private LockResult parseLockResponse(Map<String, Object> resp) {
        UUID lockId = UUID.fromString((String) resp.get("lockId"));
        long total  = ((Number) resp.get("totalAmountMinor")).longValue();
        String cur  = (String) resp.get("currency");
        List<Map<String, Object>> seats = (List<Map<String, Object>>) resp.get("seats");
        List<LockedSeatRef> refs = seats.stream().map(s -> new LockedSeatRef(
                UUID.fromString((String) s.get("eventSeatId")),
                UUID.fromString((String) s.get("venueSeatId")),
                UUID.fromString((String) s.get("sectionId")),
                ((Number) s.get("priceCents")).longValue())).toList();
        return new LockResult(lockId, total, cur, refs);
    }

    public record LockedSeatRef(UUID eventSeatId, UUID venueSeatId, UUID sectionId, long priceCents) {}
    public record LockResult(UUID lockId, long totalAmountMinor, String currency, List<LockedSeatRef> seats) {}

    @SuppressWarnings("unchecked")
    public List<LockedSeatRef> fetchSeatsByBooking(UUID bookingId) {
        HttpHeaders h = headers();
        try {
            List<Map<String, Object>> resp = restTemplate.exchange(
                    baseUrl + "/internal/seats/by-booking/" + bookingId,
                    HttpMethod.GET, new HttpEntity<>(h), List.class).getBody();
            if (resp == null) return List.of();
            return resp.stream().map(s -> new LockedSeatRef(
                    UUID.fromString((String) s.get("eventSeatId")),
                    UUID.fromString((String) s.get("venueSeatId")),
                    UUID.fromString((String) s.get("sectionId")),
                    ((Number) s.get("priceCents")).longValue())).toList();
        } catch (HttpStatusCodeException e) {
            throw new BusinessException("FETCH_SEATS_FAILED",
                    "Failed to fetch booked seats: " + e.getResponseBodyAsString(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}