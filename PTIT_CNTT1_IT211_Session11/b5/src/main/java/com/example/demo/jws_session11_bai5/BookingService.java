package com.example.demo.jws_session11_bai5;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserClient userClient;
    private final NotificationClient notificationClient;
    private final Clock clock;

    public BookingService(
            BookingRepository bookingRepository,
            UserClient userClient,
            NotificationClient notificationClient,
            Clock clock
    ) {
        this.bookingRepository = bookingRepository;
        this.userClient = userClient;
        this.notificationClient = notificationClient;
        this.clock = clock;
    }

    public BookingResponse createBooking(BookingRequest request) {
        validateRequest(request);

        UserProfile user = userClient.findActiveUser(request.userId())
                .filter(UserProfile::active)
                .orElseThrow(() -> new BookingException(
                        BookingErrorCode.USER_NOT_FOUND,
                        "Active user was not found"
                ));

        if (bookingRepository.existsActiveBooking(request.providerId(), request.startsAt())) {
            throw new BookingException(
                    BookingErrorCode.SLOT_UNAVAILABLE,
                    "The requested booking slot is already taken"
            );
        }

        BookingResponse booking = new BookingResponse(
                UUID.randomUUID(),
                request.userId(),
                request.providerId(),
                request.startsAt(),
                request.durationMinutes(),
                BookingStatus.CONFIRMED
        );
        bookingRepository.save(booking);
        notificationClient.bookingCreated(booking, user.email());
        return booking;
    }

    public BookingResponse findBooking(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingException(
                        BookingErrorCode.BOOKING_NOT_FOUND,
                        "Booking was not found"
                ));
    }

    public BookingResponse cancelBooking(UUID bookingId) {
        BookingResponse existing = findBooking(bookingId);
        if (existing.status() == BookingStatus.CANCELLED) {
            return existing;
        }

        BookingResponse cancelled = new BookingResponse(
                existing.id(),
                existing.userId(),
                existing.providerId(),
                existing.startsAt(),
                existing.durationMinutes(),
                BookingStatus.CANCELLED
        );
        bookingRepository.save(cancelled);
        notificationClient.bookingCancelled(cancelled);
        return cancelled;
    }

    private void validateRequest(BookingRequest request) {
        if (request == null) {
            throw invalidRequest("Booking request is required");
        }
        if (request.userId() == null || request.providerId() == null || request.startsAt() == null) {
            throw invalidRequest("User, provider and start time are required");
        }
        if (request.durationMinutes() < 15 || request.durationMinutes() > 240) {
            throw invalidRequest("Duration must be between 15 and 240 minutes");
        }
        if (request.startsAt().isBefore(clock.instant())) {
            throw invalidRequest("Booking start time must not be in the past");
        }
    }

    private BookingException invalidRequest(String message) {
        return new BookingException(BookingErrorCode.INVALID_REQUEST, message);
    }
}
