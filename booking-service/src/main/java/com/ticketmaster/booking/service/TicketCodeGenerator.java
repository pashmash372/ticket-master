package com.ticketmaster.booking.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class TicketCodeGenerator {

    private static final SecureRandom RNG = new SecureRandom();
    private static final String ALPHA = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** Human-friendly: TKT-20260514-AB12CD34 */
    public String generateTicketNumber() {
        StringBuilder sb = new StringBuilder("TKT-");
        sb.append(TS.format(OffsetDateTime.now())).append("-");
        for (int i = 0; i < 8; i++) sb.append(ALPHA.charAt(RNG.nextInt(ALPHA.length())));
        return sb.toString();
    }

    /** Opaque code used for scan validation. */
    public String generateTicketCode() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}