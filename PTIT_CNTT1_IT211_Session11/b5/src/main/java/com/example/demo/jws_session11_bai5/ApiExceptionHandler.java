package com.example.demo.jws_session11_bai5;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(BookingException.class)
    public ResponseEntity<ErrorResponse> handleBookingException(BookingException exception) {
        HttpStatus status = switch (exception.getCode()) {
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            case USER_NOT_FOUND, BOOKING_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case SLOT_UNAVAILABLE -> HttpStatus.CONFLICT;
        };

        return ResponseEntity.status(status)
                .body(new ErrorResponse(exception.getCode().name(), exception.getMessage()));
    }
}
