package com.example.demo.jws_session11_bai3.repository;

import com.example.demo.jws_session11_bai3.model.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(Long productId);
}
