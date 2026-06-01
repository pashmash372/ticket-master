package com.ticketmaster.booking.service;

import com.ticketmaster.booking.client.AllocationClient;
import com.ticketmaster.booking.client.PaymentClient;
import com.ticketmaster.booking.dto.CheckoutRequest;
import com.ticketmaster.booking.dto.CheckoutResponse;
import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckoutService {

    private final AllocationClient allocationClient;
    private final PaymentClient paymentClient;

    /**
     * Lock-before-pay: lock seats first, then initiate payment.
     * If payment init fails, release the lock so seats become available again.
     */
    @Transactional
    public CheckoutResponse checkout(UUID userId, CheckoutRequest req, String idempotencyKey) {
        // 1. Lock
        AllocationClient.LockResult lock = allocationClient.lockSeats(
                req.eventId(), userId, req.venueSeatIds(),
                idempotencyKey != null ? idempotencyKey + ":lock" : null);
        log.info("Locked {} seats for user={} event={} lockId={}",
                lock.seats().size(), userId, req.eventId(), lock.lockId());

        // 2. Initiate payment
        PaymentClient.InitiateResult pay;
        try {
            pay = paymentClient.initiate(userId, req.eventId(), lock.lockId(),
                    lock.totalAmountMinor(), lock.currency(),
                    idempotencyKey != null ? idempotencyKey + ":pay" : null);
        } catch (Exception e) {
            log.error("Payment initiation failed, releasing lock {}", lock.lockId());
            allocationClient.releaseSeats(lock.lockId(), null);
            throw new BusinessException("PAYMENT_INIT_FAILED",
                    "Payment initiation failed; seats released. Cause: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY);
        }

        return new CheckoutResponse(
                lock.lockId(), pay.paymentId(), pay.providerOrderId(),
                pay.amountMinor(), pay.currency(), pay.status(),
                "Complete payment to confirm booking");
    }
}