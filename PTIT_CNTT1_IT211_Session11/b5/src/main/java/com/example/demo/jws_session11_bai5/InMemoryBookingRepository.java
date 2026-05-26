package com.example.demo.jws_session11_bai5;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, BookingResponse> bookings = new ConcurrentHashMap<>();

    @Override
    public BookingResponse save(BookingResponse booking) {
        bookings.put(booking.id(), booking);
        return booking;
    }

    @Override
    public Optional<BookingResponse> findById(UUID bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    @Override
    public boolean existsActiveBooking(UUID providerId, Instant startsAt) {
        return bookings.values().stream()
                .anyMatch(booking -> booking.providerId().equals(providerId)
                        && booking.startsAt().equals(startsAt)
                        && booking.status() == BookingStatus.CONFIRMED);
    }
}
