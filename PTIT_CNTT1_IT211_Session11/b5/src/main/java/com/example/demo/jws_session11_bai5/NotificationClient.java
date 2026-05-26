package com.example.demo.jws_session11_bai5;

public interface NotificationClient {
    void bookingCreated(BookingResponse booking, String email);

    void bookingCancelled(BookingResponse booking);
}
