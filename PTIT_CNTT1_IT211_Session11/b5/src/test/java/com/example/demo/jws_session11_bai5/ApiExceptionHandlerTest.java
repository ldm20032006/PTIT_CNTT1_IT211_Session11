package com.example.demo.jws_session11_bai5;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void mapsInvalidRequestToBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleBookingException(
                new BookingException(BookingErrorCode.INVALID_REQUEST, "Invalid")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("INVALID_REQUEST", response.getBody().code());
    }

    @Test
    void mapsMissingUserToNotFound() {
        ResponseEntity<ErrorResponse> response = handler.handleBookingException(
                new BookingException(BookingErrorCode.USER_NOT_FOUND, "Missing user")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("USER_NOT_FOUND", response.getBody().code());
    }

    @Test
    void mapsMissingBookingToNotFound() {
        ResponseEntity<ErrorResponse> response = handler.handleBookingException(
                new BookingException(BookingErrorCode.BOOKING_NOT_FOUND, "Missing booking")
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("BOOKING_NOT_FOUND", response.getBody().code());
    }

    @Test
    void mapsSlotConflictToConflict() {
        ResponseEntity<ErrorResponse> response = handler.handleBookingException(
                new BookingException(BookingErrorCode.SLOT_UNAVAILABLE, "Taken")
        );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("SLOT_UNAVAILABLE", response.getBody().code());
    }
}
