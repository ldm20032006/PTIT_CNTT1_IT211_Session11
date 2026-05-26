package com.example.demo.jws_session11_bai5;

import java.util.Optional;
import java.util.UUID;

public interface UserClient {
    Optional<UserProfile> findActiveUser(UUID userId);
}
