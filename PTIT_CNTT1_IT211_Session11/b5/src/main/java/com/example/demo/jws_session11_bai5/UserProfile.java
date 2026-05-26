package com.example.demo.jws_session11_bai5;

import java.util.UUID;

public record UserProfile(
        UUID id,
        String email,
        boolean active
) {
}
