package com.project.ecommerce.controller;

import com.project.ecommerce.dto.CartItemRequestDTO;
import com.project.ecommerce.dto.CartItemResponseDTO;
import com.project.ecommerce.entity.CartItem;
import com.project.ecommerce.exception.*;
import com.project.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/cart")
@PreAuthorize("hasRole('USER')")
public class CartController {

    @Autowired
    private CartService cartService;
    @PostMapping("/items")
    public ResponseEntity<String> addToCart(@RequestBody @Valid CartItemRequestDTO cartItem, Authentication authentication) throws UserNotFoundException, ItemNotFoundException, ItemAlreadyExistsInCartException, InsufficientStockException {
        System.out.println(authentication.getName());
        cartService.addToCart(cartItem,authentication.getName());
        return new ResponseEntity<>("Added to cart", HttpStatus.CREATED);
    }

    @PutMapping("/items")
    public ResponseEntity<CartItemResponseDTO> updateCartItem(@RequestBody @Valid CartItemRequestDTO updatedCartItem, Authentication authentication) throws ItemNotFoundException, BadRequestException, ProductNotFoundException {
        CartItemResponseDTO cartItemResponseDTO=cartService.updateCartItem(updatedCartItem, authentication.getName());
        return new ResponseEntity<>(cartItemResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/items/{prodId}")
    public ResponseEntity<String> deleteCartItem(@PathVariable Long prodId,Authentication authentication) throws ItemNotFoundException {
        cartService.deleteCartItem(prodId,authentication.getName());
        return new ResponseEntity<>("Cart item deleted", HttpStatus.OK);
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItemResponseDTO>> getCartItems(Authentication authentication) throws UserNotFoundException, CartNotFoundException {
        List<CartItemResponseDTO> cartItems=cartService.getCartItems(authentication.getName());
        return new ResponseEntity<>(cartItems, HttpStatus.OK);
    }

    @DeleteMapping("/items/clear")
    public ResponseEntity<String> clearCart(Authentication authentication) throws UserNotFoundException, CartNotFoundException {
        cartService.clearCart(authentication.getName());
        return new ResponseEntity<>("Cart cleared", HttpStatus.OK);
    }

}

