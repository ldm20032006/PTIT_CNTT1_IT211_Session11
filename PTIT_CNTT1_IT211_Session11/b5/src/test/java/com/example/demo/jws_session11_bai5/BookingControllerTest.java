package com.example.demo.jws_session11_bai5;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BookingControllerTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant FUTURE_SLOT = Instant.parse("2026-01-02T09:00:00Z");

    @Test
    void createFindAndCancelBookingThroughController() {
        BookingController controller = new BookingController(new BookingService(
                new InMemoryBookingRepository(),
                userId -> Optional.of(new UserProfile(userId, "user@example.com", true)),
                new NoopNotificationClient(),
                Clock.fixed(NOW, ZoneOffset.UTC)
        ));

        ResponseEntity<BookingResponse> createdResponse = controller.createBooking(
                new BookingRequest(UUID.randomUUID(), UUID.randomUUID(), FUTURE_SLOT, 30)
        );
        BookingResponse created = createdResponse.getBody();

        assertEquals(HttpStatus.CREATED, createdResponse.getStatusCode());
        assertNotNull(created);

        ResponseEntity<BookingResponse> foundResponse = controller.findBooking(created.id());
        assertEquals(HttpStatus.OK, foundResponse.getStatusCode());
        assertEquals(created.id(), foundResponse.getBody().id());

        ResponseEntity<BookingResponse> cancelledResponse = controller.cancelBooking(created.id());
        assertEquals(HttpStatus.OK, cancelledResponse.getStatusCode());
        assertEquals(BookingStatus.CANCELLED, cancelledResponse.getBody().status());
    }

    private static class NoopNotificationClient implements NotificationClient {
        @Override
        public void bookingCreated(BookingResponse booking, String email) {
        }

        @Override
        public void bookingCancelled(BookingResponse booking) {
        }
    }
}
