package com.example.demo.jws_session11_bai5;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingNotificationClient implements NotificationClient {
    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationClient.class);

    @Override
    public void bookingCreated(BookingResponse booking, String email) {
        log.info("Booking {} created for {}", booking.id(), email);
    }

    @Override
    public void bookingCancelled(BookingResponse booking) {
        log.info("Booking {} cancelled", booking.id());
    }
}
