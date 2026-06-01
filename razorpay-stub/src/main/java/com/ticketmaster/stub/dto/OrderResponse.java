package com.ticketmaster.stub.dto;

public record OrderResponse(String id, long amount, String currency, String receipt, String status) {}