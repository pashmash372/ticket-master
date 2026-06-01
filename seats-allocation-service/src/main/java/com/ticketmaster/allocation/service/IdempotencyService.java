package com.ticketmaster.allocation.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketmaster.allocation.entity.AllocationIdempotency;
import com.ticketmaster.allocation.repository.AllocationIdempotencyRepository;
import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final AllocationIdempotencyRepository repo;
    private final ObjectMapper objectMapper;

    /**
     * Run an operation idempotently. If the same key+operation has been seen,
     * return the cached response. Different request body for same key = conflict.
     */
    @Transactional
    public <T> T runIdempotent(String key, String operation, Object requestBody,
                               Class<T> responseType, Supplier<T> action) {
        if (key == null || key.isBlank()) {
            return action.get(); // no idempotency requested
        }
        String hash = sha256(toJson(requestBody));
        Optional<AllocationIdempotency> existing = repo.findByIdempotencyKeyAndOperation(key, operation);

        if (existing.isPresent()) {
            AllocationIdempotency record = existing.get();
            if (!record.getRequestHash().equals(hash)) {
                throw new BusinessException("IDEMPOTENCY_CONFLICT",
                        "Idempotency key reused with different payload", HttpStatus.CONFLICT);
            }
            try {
                return objectMapper.readValue(record.getResponseBody(), responseType);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Failed to deserialize cached idempotent response", e);
            }
        }

        T result = action.get();
        repo.save(AllocationIdempotency.builder()
                .idempotencyKey(key)
                .operation(operation)
                .requestHash(hash)
                .responseBody(toJson(result))
                .build());
        return result;
    }

    private String toJson(Object o) {
        try { return objectMapper.writeValueAsString(o); }
        catch (JsonProcessingException e) { throw new IllegalStateException(e); }
    }

    private String sha256(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}