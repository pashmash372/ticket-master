package com.ticketmaster.booking.service;

import com.ticketmaster.booking.dto.BookingResponse;
import com.ticketmaster.booking.dto.TicketResponse;
import com.ticketmaster.booking.entity.Booking;
import com.ticketmaster.booking.repository.BookingRepository;
import com.ticketmaster.booking.repository.TicketRepository;
import com.ticketmaster.common.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingQueryService {

    private final BookingRepository bookingRepo;
    private final TicketRepository ticketRepo;

    public Page<BookingResponse> listForUser(UUID userId, int page, int size) {
        return bookingRepo.findByUserId(userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(BookingResponse::from);
    }

    public BookingResponse get(UUID userId, UUID bookingId) {
        Booking b = bookingRepo.findById(bookingId).orElseThrow(() ->
                new BusinessException("BOOKING_NOT_FOUND", "Booking not found", HttpStatus.NOT_FOUND));
        if (!b.getUserId().equals(userId)) {
            throw new BusinessException("FORBIDDEN", "Not your booking", HttpStatus.FORBIDDEN);
        }
        return BookingResponse.from(b);
    }

    public List<TicketResponse> ticketsForBooking(UUID userId, UUID bookingId) {
        Booking b = bookingRepo.findById(bookingId).orElseThrow(() ->
                new BusinessException("BOOKING_NOT_FOUND", "Booking not found", HttpStatus.NOT_FOUND));
        if (!b.getUserId().equals(userId)) {
            throw new BusinessException("FORBIDDEN", "Not your booking", HttpStatus.FORBIDDEN);
        }
        return ticketRepo.findByBookingId(bookingId).stream().map(TicketResponse::from).toList();
    }

    public TicketResponse scan(String ticketCode) {
        return ticketRepo.findByTicketCode(ticketCode).map(TicketResponse::from)
                .orElseThrow(() -> new BusinessException("TICKET_NOT_FOUND", "Ticket not found", HttpStatus.NOT_FOUND));
    }
}