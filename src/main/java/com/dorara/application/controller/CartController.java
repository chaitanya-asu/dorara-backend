package com.dorara.application.controller;

import com.dorara.application.entity.Cart;
import com.dorara.application.service.CartService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ✅ Add item
    @PostMapping
    public Cart addToCart(@RequestParam Long productId,
                          @RequestParam Integer quantity,
                          Authentication authentication) {

        String email = authentication.getName();
        return cartService.addToCart(email, productId, quantity);
    }

    // ✅ Get cart
    @GetMapping
    public Cart getCart(Authentication authentication) {
        return cartService.getCartItems(authentication.getName());
    }

    // ✅ Remove item
    @DeleteMapping
    public Cart removeItem(@RequestParam Long productId,
                           Authentication authentication) {

        return cartService.removeItem(authentication.getName(), productId);
    }

    // ✅ Clear cart
    @DeleteMapping("/clear")
    public void clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
    }
}