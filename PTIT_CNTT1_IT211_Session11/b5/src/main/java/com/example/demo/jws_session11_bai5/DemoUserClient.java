package com.example.demo.jws_session11_bai5;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class DemoUserClient implements UserClient {
    @Override
    public Optional<UserProfile> findActiveUser(UUID userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return Optional.of(new UserProfile(userId, "demo-user@example.com", true));
    }
}
