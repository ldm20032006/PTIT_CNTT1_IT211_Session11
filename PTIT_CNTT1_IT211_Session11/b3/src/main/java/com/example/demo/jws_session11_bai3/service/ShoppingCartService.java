package com.example.demo.jws_session11_bai3.service;

import com.example.demo.jws_session11_bai3.model.CartItem;
import com.example.demo.jws_session11_bai3.model.Product;
import com.example.demo.jws_session11_bai3.model.ShoppingCart;
import com.example.demo.jws_session11_bai3.repository.CartRepository;
import com.example.demo.jws_session11_bai3.repository.ProductRepository;

import java.util.Optional;

public class ShoppingCartService {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public ShoppingCartService(ProductRepository productRepository, CartRepository cartRepository) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    public ShoppingCart addProductToCart(Long userId, Long productId, int quantity) {
        validatePositiveQuantity(quantity);

        Product product = findExistingProduct(productId);
        ShoppingCart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> new ShoppingCart(userId));

        Optional<CartItem> existingItem = cart.findItem(productId);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int requestedQuantity = item.getQuantity() + quantity;
            validateStock(product, requestedQuantity);
            item.setQuantity(requestedQuantity);
            item.setUnitPrice(product.getPrice());
        } else {
            validateStock(product, quantity);
            cart.addItem(new CartItem(productId, quantity, product.getPrice()));
        }

        cart.recalculateTotal();
        return cartRepository.save(cart);
    }

    public ShoppingCart updateProductQuantity(Long userId, Long productId, int quantity) {
        validatePositiveQuantity(quantity);

        ShoppingCart cart = findExistingCart(userId);
        CartItem item = cart.findItem(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product is not in the cart: " + productId));
        Product product = findExistingProduct(productId);

        validateStock(product, quantity);
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());

        cart.recalculateTotal();
        return cartRepository.save(cart);
    }

    public ShoppingCart removeProductFromCart(Long userId, Long productId) {
        ShoppingCart cart = findExistingCart(userId);
        cart.findItem(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product is not in the cart: " + productId));

        // Product deletion must not block users from removing stale cart items.
        findProduct(productId);

        cart.removeItem(productId);
        cart.recalculateTotal();
        return cartRepository.save(cart);
    }

    private ShoppingCart findExistingCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for user: " + userId));
    }

    private Product findExistingProduct(Long productId) {
        return findProduct(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
    }

    private Optional<Product> findProduct(Long productId) {
        Optional<Product> product = productRepository.findById(productId);
        return product == null ? Optional.empty() : product;
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }

    private void validateStock(Product product, int requestedQuantity) {
        if (requestedQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock for product " + product.getId()
                            + ". Requested: " + requestedQuantity
                            + ", available: " + product.getStockQuantity());
        }
    }
}
