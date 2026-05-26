package com.example.demo.jws_session11_bai3.repository;

import com.example.demo.jws_session11_bai3.model.ShoppingCart;

import java.util.Optional;

public interface CartRepository {
    Optional<ShoppingCart> findByUserId(Long userId);

    ShoppingCart save(ShoppingCart shoppingCart);
}
