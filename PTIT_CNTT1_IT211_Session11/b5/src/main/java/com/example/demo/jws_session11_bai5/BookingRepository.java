package com.example.demo.jws_session11_bai5;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository {
    BookingResponse save(BookingResponse booking);

    Optional<BookingResponse> findById(UUID bookingId);

    boolean existsActiveBooking(UUID providerId, Instant startsAt);
}
