package com.example.demo.jws_session11_bai5;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID userId,
        UUID providerId,
        Instant startsAt,
        int durationMinutes,
        BookingStatus status
) {
}
