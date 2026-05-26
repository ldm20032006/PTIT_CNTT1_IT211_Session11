package com.example.demo.jws_session11_bai3.service;

import com.example.demo.jws_session11_bai3.model.CartItem;
import com.example.demo.jws_session11_bai3.model.Product;
import com.example.demo.jws_session11_bai3.model.ShoppingCart;
import com.example.demo.jws_session11_bai3.repository.CartRepository;
import com.example.demo.jws_session11_bai3.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ShoppingCartServiceTest {
    private static final Long USER_ID = 1L;
    private static final Long PRODUCT_ID = 10L;
    private static final Long OTHER_PRODUCT_ID = 20L;

    private ProductRepository productRepository;
    private CartRepository cartRepository;
    private ShoppingCartService shoppingCartService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        cartRepository = mock(CartRepository.class);
        shoppingCartService = new ShoppingCartService(productRepository, cartRepository);
    }

    @Test
    void addProductToExistingCartWhenStockAvailableAddsItemAndSavesCart() {
        Product product = product(PRODUCT_ID, "Keyboard", "150.00", 10);
        ShoppingCart existingCart = cart(USER_ID);
        stubSaveReturnsArgument();
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        ShoppingCart result = shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 2);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).findByUserId(USER_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        ShoppingCart savedCart = cartCaptor.getValue();
        assertSame(savedCart, result);
        assertEquals(USER_ID, savedCart.getUserId());
        assertEquals(1, savedCart.getItems().size());
        CartItem savedItem = savedCart.findItem(PRODUCT_ID).orElseThrow();
        assertEquals(2, savedItem.getQuantity());
        assertMoney("150.00", savedItem.getUnitPrice());
        assertMoney("300.00", savedCart.getTotalAmount());
    }

    @Test
    void addProductToMissingCartCreatesNewCartForUser() {
        Product product = product(PRODUCT_ID, "Mouse", "50.00", 8);
        stubSaveReturnsArgument();
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 3);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).findByUserId(USER_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        ShoppingCart savedCart = cartCaptor.getValue();
        assertEquals(USER_ID, savedCart.getUserId());
        assertEquals(1, savedCart.getItems().size());
        CartItem savedItem = savedCart.findItem(PRODUCT_ID).orElseThrow();
        assertEquals(3, savedItem.getQuantity());
        assertMoney("50.00", savedItem.getUnitPrice());
        assertMoney("150.00", savedCart.getTotalAmount());
    }

    @Test
    void addExistingProductIncreasesQuantityAndRefreshesCurrentPrice() {
        Product product = product(PRODUCT_ID, "Monitor", "120.00", 5);
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 2, "100.00"));
        stubSaveReturnsArgument();
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 3);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).findByUserId(USER_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        CartItem savedItem = cartCaptor.getValue().findItem(PRODUCT_ID).orElseThrow();
        assertEquals(5, savedItem.getQuantity());
        assertMoney("120.00", savedItem.getUnitPrice());
        assertMoney("600.00", cartCaptor.getValue().getTotalAmount());
    }

    @Test
    void addProductWithZeroQuantityThrowsAndDoesNotCallRepositories() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 0));

        assertEquals("Quantity must be positive", exception.getMessage());
        verifyNoInteractions(productRepository, cartRepository);
    }

    @Test
    void addProductThatDoesNotExistThrowsAndDoesNotSaveCart() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 1));

        assertEquals("Product not found: " + PRODUCT_ID, exception.getMessage());
        verify(productRepository).findById(PRODUCT_ID);
        verifyNoInteractions(cartRepository);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void addProductWhenRequestedQuantityExceedsStockThrowsAndDoesNotSaveCart() {
        Product product = product(PRODUCT_ID, "Headset", "90.00", 5);
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 4, "90.00"));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.addProductToCart(USER_ID, PRODUCT_ID, 2));

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        assertTrue(exception.getMessage().contains("Requested: 6"));
        assertTrue(exception.getMessage().contains("available: 5"));
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).findByUserId(USER_ID);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(productRepository, cartRepository);
    }

    @Test
    void updateProductQuantityWhenStockAvailableUpdatesQuantityPriceAndTotal() {
        Product product = product(PRODUCT_ID, "SSD", "125.00", 10);
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 1, "100.00"));
        stubSaveReturnsArgument();
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        ShoppingCart result = shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 4);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).findByUserId(USER_ID);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        ShoppingCart savedCart = cartCaptor.getValue();
        assertSame(savedCart, result);
        CartItem savedItem = savedCart.findItem(PRODUCT_ID).orElseThrow();
        assertEquals(4, savedItem.getQuantity());
        assertMoney("125.00", savedItem.getUnitPrice());
        assertMoney("500.00", savedCart.getTotalAmount());
    }

    @Test
    void updateProductQuantityAfterStockReducedByAnotherUserThrowsAndDoesNotSave() {
        Product productAfterOtherPurchase = product(PRODUCT_ID, "SSD", "125.00", 5);
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 5, "125.00"));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(productAfterOtherPurchase));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 7));

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        assertTrue(exception.getMessage().contains("Requested: 7"));
        assertTrue(exception.getMessage().contains("available: 5"));
        verify(cartRepository).findByUserId(USER_ID);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(productRepository, cartRepository);
    }

    @Test
    void updateProductQuantityWithNegativeQuantityThrowsAndDoesNotCallRepositories() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, -1));

        assertEquals("Quantity must be positive", exception.getMessage());
        verifyNoInteractions(productRepository, cartRepository);
    }

    @Test
    void updateProductQuantityWhenCartDoesNotExistThrowsAndDoesNotSave() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 2));

        assertEquals("Cart not found for user: " + USER_ID, exception.getMessage());
        verify(cartRepository).findByUserId(USER_ID);
        verifyNoInteractions(productRepository);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(cartRepository);
    }

    @Test
    void updateProductQuantityWhenItemIsNotInCartThrowsAndDoesNotSave() {
        ShoppingCart existingCart = cart(USER_ID, item(OTHER_PRODUCT_ID, 1, "20.00"));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 2));

        assertEquals("Product is not in the cart: " + PRODUCT_ID, exception.getMessage());
        verify(cartRepository).findByUserId(USER_ID);
        verifyNoInteractions(productRepository);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(cartRepository);
    }

    @Test
    void updateProductQuantityWhenProductWasDeletedThrowsAndDoesNotSave() {
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 1, "100.00"));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.updateProductQuantity(USER_ID, PRODUCT_ID, 2));

        assertEquals("Product not found: " + PRODUCT_ID, exception.getMessage());
        verify(cartRepository).findByUserId(USER_ID);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(productRepository, cartRepository);
    }

    @Test
    void removeProductFromCartWhenItemExistsRemovesItemAndSavesCart() {
        Product product = product(PRODUCT_ID, "Tablet", "200.00", 3);
        ShoppingCart existingCart = cart(
                USER_ID,
                item(PRODUCT_ID, 1, "200.00"),
                item(OTHER_PRODUCT_ID, 2, "25.00"));
        stubSaveReturnsArgument();
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        ShoppingCart result = shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).findByUserId(USER_ID);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        ShoppingCart savedCart = cartCaptor.getValue();
        assertSame(savedCart, result);
        assertFalse(savedCart.findItem(PRODUCT_ID).isPresent());
        assertTrue(savedCart.findItem(OTHER_PRODUCT_ID).isPresent());
        assertEquals(1, savedCart.getItems().size());
        assertMoney("50.00", savedCart.getTotalAmount());
    }

    @Test
    void removeProductFromCartWhenProductWasDeletedStillRemovesItemAndSavesCart() {
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 1, "200.00"));
        stubSaveReturnsArgument();
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).findByUserId(USER_ID);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        ShoppingCart savedCart = cartCaptor.getValue();
        assertFalse(savedCart.findItem(PRODUCT_ID).isPresent());
        assertTrue(savedCart.getItems().isEmpty());
        assertMoney("0", savedCart.getTotalAmount());
    }

    @Test
    void removeProductFromCartWhenProductRepositoryReturnsNullStillRemovesItemAndSavesCart() {
        ShoppingCart existingCart = cart(USER_ID, item(PRODUCT_ID, 1, "200.00"));
        stubSaveReturnsArgument();
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(null);

        shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID);

        ArgumentCaptor<ShoppingCart> cartCaptor = ArgumentCaptor.forClass(ShoppingCart.class);
        verify(cartRepository).findByUserId(USER_ID);
        verify(productRepository).findById(PRODUCT_ID);
        verify(cartRepository).save(cartCaptor.capture());
        verifyNoMoreInteractions(productRepository, cartRepository);

        assertTrue(cartCaptor.getValue().getItems().isEmpty());
        assertMoney("0", cartCaptor.getValue().getTotalAmount());
    }

    @Test
    void removeProductFromCartWhenItemIsNotInCartThrowsAndDoesNotSave() {
        ShoppingCart existingCart = cart(USER_ID, item(OTHER_PRODUCT_ID, 1, "20.00"));
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingCart));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> shoppingCartService.removeProductFromCart(USER_ID, PRODUCT_ID));

        assertEquals("Product is not in the cart: " + PRODUCT_ID, exception.getMessage());
        verify(cartRepository).findByUserId(USER_ID);
        verifyNoInteractions(productRepository);
        verify(cartRepository, never()).save(any(ShoppingCart.class));
        verifyNoMoreInteractions(cartRepository);
    }

    private void stubSaveReturnsArgument() {
        when(cartRepository.save(any(ShoppingCart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static Product product(Long productId, String name, String price, int stockQuantity) {
        return new Product(productId, name, new BigDecimal(price), stockQuantity);
    }

    private static ShoppingCart cart(Long userId, CartItem... items) {
        ShoppingCart cart = new ShoppingCart(userId);
        for (CartItem item : items) {
            cart.addItem(item);
        }
        cart.recalculateTotal();
        return cart;
    }

    private static CartItem item(Long productId, int quantity, String unitPrice) {
        return new CartItem(productId, quantity, new BigDecimal(unitPrice));
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
