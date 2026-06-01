package com.ticketmaster.payment.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class RazorpayClient {

    private final RestTemplate restTemplate;

    @Value("${app.provider.razorpay.base-url}")
    private String baseUrl;

    public ProviderOrder createOrder(long amountMinor, String currency, String receipt) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
                "amount", amountMinor,
                "currency", currency,
                "receipt", receipt
        );
        @SuppressWarnings("unchecked")
        Map<String, Object> resp = restTemplate.postForObject(
                baseUrl + "/v1/orders", new HttpEntity<>(body, h), Map.class);
        if (resp == null || resp.get("id") == null) {
            throw new IllegalStateException("Razorpay stub returned no order id");
        }
        return new ProviderOrder((String) resp.get("id"), amountMinor, currency);
    }

    public record ProviderOrder(String orderId, long amountMinor, String currency) {}
}