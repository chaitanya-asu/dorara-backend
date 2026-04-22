package com.dorara.application.service;

import com.dorara.application.entity.*;
import com.dorara.application.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // ✅ Get or create cart
    private Cart getCart(String email) {
        return cartRepository.findByUserEmail(email)
                .orElseGet(() -> {
                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    Cart cart = new Cart();
                    cart.setUser(user);
                    cart.setItems(new ArrayList<>());

                    return cartRepository.save(cart);
                });
    }

    // ✅ Add to cart
    public Cart addToCart(String email, Long productId, Integer quantity) {

        Cart cart = getCart(email);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // check if already exists
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                return cartRepository.save(cart);
            }
        }

        // new item
        CartItem newItem = new CartItem();
        newItem.setCart(cart);
        newItem.setProduct(product);
        newItem.setQuantity(quantity);

        cart.getItems().add(newItem);

        return cartRepository.save(cart);
    }

    // ✅ Get cart
    public Cart getCartItems(String email) {
        return getCart(email);
    }

    // ✅ Remove item
    public Cart removeItem(String email, Long productId) {

        Cart cart = getCart(email);

        cart.getItems().removeIf(item ->
                item.getProduct().getId().equals(productId)
        );

        return cartRepository.save(cart);
    }

    // ✅ Clear cart
    public void clearCart(String email) {
        Cart cart = getCart(email);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}