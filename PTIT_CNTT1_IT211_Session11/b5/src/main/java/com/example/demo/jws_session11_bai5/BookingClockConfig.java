package com.example.demo.jws_session11_bai5;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BookingClockConfig {
    @Bean
    Clock bookingClock() {
        return Clock.systemUTC();
    }
}
