package com.example.demo.jws_session11_bai5;

public class BookingException extends RuntimeException {
    private final BookingErrorCode code;

    public BookingException(BookingErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public BookingErrorCode getCode() {
        return code;
    }
}
