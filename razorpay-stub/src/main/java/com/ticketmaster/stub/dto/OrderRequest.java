package com.ticketmaster.stub.dto;

public record OrderRequest(long amount, String currency, String receipt) {}