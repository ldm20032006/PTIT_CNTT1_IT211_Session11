package com.example.demo.jws_session11_bai5;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingServiceTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant FUTURE_SLOT = Instant.parse("2026-01-02T09:00:00Z");

    private InMemoryBookingRepository repository;
    private FakeUserClient userClient;
    private SpyNotificationClient notificationClient;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBookingRepository();
        userClient = new FakeUserClient();
        notificationClient = new SpyNotificationClient();
        bookingService = new BookingService(
                repository,
                userClient,
                notificationClient,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void createBookingPersistsConfirmedBookingAndSendsNotification() {
        UUID userId = userClient.addActiveUser();
        UUID providerId = UUID.randomUUID();

        BookingResponse booking = bookingService.createBooking(
                new BookingRequest(userId, providerId, FUTURE_SLOT, 30)
        );

        assertNotNull(booking.id());
        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertTrue(repository.findById(booking.id()).isPresent());
        assertEquals(1, notificationClient.createdCount);
    }

    @Test
    void createBookingRejectsNullRequest() {
        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(null)
        );

        assertEquals(BookingErrorCode.INVALID_REQUEST, exception.getCode());
        assertEquals(0, notificationClient.createdCount);
    }

    @Test
    void createBookingRejectsMissingRequiredFields() {
        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(new BookingRequest(null, UUID.randomUUID(), FUTURE_SLOT, 30))
        );

        assertEquals(BookingErrorCode.INVALID_REQUEST, exception.getCode());
    }

    @Test
    void createBookingRejectsTooShortDuration() {
        UUID userId = userClient.addActiveUser();

        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(new BookingRequest(userId, UUID.randomUUID(), FUTURE_SLOT, 10))
        );

        assertEquals(BookingErrorCode.INVALID_REQUEST, exception.getCode());
    }

    @Test
    void createBookingRejectsTooLongDuration() {
        UUID userId = userClient.addActiveUser();

        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(new BookingRequest(userId, UUID.randomUUID(), FUTURE_SLOT, 300))
        );

        assertEquals(BookingErrorCode.INVALID_REQUEST, exception.getCode());
    }

    @Test
    void createBookingRejectsPastSlot() {
        UUID userId = userClient.addActiveUser();
        BookingRequest request = new BookingRequest(
                userId,
                UUID.randomUUID(),
                NOW.minusSeconds(60),
                30
        );

        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(request)
        );

        assertEquals(BookingErrorCode.INVALID_REQUEST, exception.getCode());
        assertEquals(0, notificationClient.createdCount);
    }

    @Test
    void createBookingRejectsUnknownUser() {
        BookingRequest request = new BookingRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                FUTURE_SLOT,
                30
        );

        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(request)
        );

        assertEquals(BookingErrorCode.USER_NOT_FOUND, exception.getCode());
    }

    @Test
    void createBookingRejectsTakenProviderSlot() {
        UUID firstUserId = userClient.addActiveUser();
        UUID secondUserId = userClient.addActiveUser();
        UUID providerId = UUID.randomUUID();
        bookingService.createBooking(new BookingRequest(firstUserId, providerId, FUTURE_SLOT, 30));

        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(new BookingRequest(secondUserId, providerId, FUTURE_SLOT, 30))
        );

        assertEquals(BookingErrorCode.SLOT_UNAVAILABLE, exception.getCode());
    }

    @Test
    void findBookingRejectsUnknownBookingId() {
        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.findBooking(UUID.randomUUID())
        );

        assertEquals(BookingErrorCode.BOOKING_NOT_FOUND, exception.getCode());
    }

    @Test
    void cancelBookingMarksBookingAsCancelledAndSendsNotification() {
        UUID userId = userClient.addActiveUser();
        BookingResponse booking = bookingService.createBooking(
                new BookingRequest(userId, UUID.randomUUID(), FUTURE_SLOT, 30)
        );

        BookingResponse cancelled = bookingService.cancelBooking(booking.id());

        assertEquals(BookingStatus.CANCELLED, cancelled.status());
        assertEquals(BookingStatus.CANCELLED, repository.findById(booking.id()).orElseThrow().status());
        assertEquals(1, notificationClient.cancelledCount);
    }

    @Test
    void cancelBookingIsIdempotentWhenBookingIsAlreadyCancelled() {
        UUID userId = userClient.addActiveUser();
        BookingResponse booking = bookingService.createBooking(
                new BookingRequest(userId, UUID.randomUUID(), FUTURE_SLOT, 30)
        );

        bookingService.cancelBooking(booking.id());
        BookingResponse secondCancel = bookingService.cancelBooking(booking.id());

        assertEquals(BookingStatus.CANCELLED, secondCancel.status());
        assertEquals(1, notificationClient.cancelledCount);
    }

    private static class FakeUserClient implements UserClient {
        private final Set<UUID> activeUsers = new HashSet<>();

        UUID addActiveUser() {
            UUID userId = UUID.randomUUID();
            activeUsers.add(userId);
            return userId;
        }

        @Override
        public Optional<UserProfile> findActiveUser(UUID userId) {
            if (!activeUsers.contains(userId)) {
                return Optional.empty();
            }
            return Optional.of(new UserProfile(userId, "user@example.com", true));
        }
    }

    private static class SpyNotificationClient implements NotificationClient {
        private int createdCount;
        private int cancelledCount;

        @Override
        public void bookingCreated(BookingResponse booking, String email) {
            createdCount++;
        }

        @Override
        public void bookingCancelled(BookingResponse booking) {
            cancelledCount++;
        }
    }
}
