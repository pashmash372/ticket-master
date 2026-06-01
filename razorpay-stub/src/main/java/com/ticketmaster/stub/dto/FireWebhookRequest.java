package com.ticketmaster.stub.dto;

public record FireWebhookRequest(String orderId, String paymentId, String status) {}