package com.ticketmaster.payment.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.payment.dto.InitiatePaymentRequest;
import com.ticketmaster.payment.dto.InitiatePaymentResponse;
import com.ticketmaster.payment.entity.Payment;
import com.ticketmaster.payment.entity.PaymentIdempotency;
import com.ticketmaster.payment.entity.PaymentStatus;
import com.ticketmaster.payment.provider.RazorpayClient;
import com.ticketmaster.payment.repository.PaymentIdempotencyRepository;
import com.ticketmaster.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final PaymentIdempotencyRepository idempotencyRepo;
    private final RazorpayClient razorpay;

    @Value("${app.provider.razorpay.provider-name}")
    private String provider;

    @Transactional
    public InitiatePaymentResponse initiate(String idempotencyKey, InitiatePaymentRequest req) {
        // Idempotency check
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<PaymentIdempotency> existing =
                    idempotencyRepo.findByUserIdAndIdempotencyKey(req.userId(), idempotencyKey);
            if (existing.isPresent()) {
                Payment p = paymentRepo.findById(existing.get().getPaymentId())
                        .orElseThrow(() -> new BusinessException(
                                "PAYMENT_NOT_FOUND", "Idempotent record points to missing payment",
                                HttpStatus.INTERNAL_SERVER_ERROR));
                return toResponse(p);
            }
        }

        RazorpayClient.ProviderOrder order = razorpay.createOrder(
                req.amountMinor(), req.currency(), "lock_" + req.lockId());

        Payment p = paymentRepo.save(Payment.builder()
                .userId(req.userId())
                .eventId(req.eventId())
                .lockId(req.lockId())
                .amountMinor(req.amountMinor())
                .currency(req.currency())
                .provider(provider)
                .providerOrderId(order.orderId())
                .status(PaymentStatus.PROCESSING)
                .build());

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            idempotencyRepo.save(PaymentIdempotency.builder()
                    .userId(req.userId())
                    .idempotencyKey(idempotencyKey)
                    .paymentId(p.getId())
                    .build());
        }
        return toResponse(p);
    }

    private InitiatePaymentResponse toResponse(Payment p) {
        return new InitiatePaymentResponse(
                p.getId(), p.getProvider(), p.getProviderOrderId(),
                p.getAmountMinor(), p.getCurrency(), p.getStatus().name());
    }
}