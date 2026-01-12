package com.project.ecommerce.service;

import com.project.ecommerce.dto.*;
import com.project.ecommerce.entity.Cart;
import com.project.ecommerce.entity.CartItem;
import com.project.ecommerce.entity.Product;
import com.project.ecommerce.entity.User;
import com.project.ecommerce.exception.*;
import com.project.ecommerce.repo.CartItemRepository;
import com.project.ecommerce.repo.CartRepository;
import com.project.ecommerce.repo.ProductRepository;
import com.project.ecommerce.repo.UserRepository;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {
    private CartRepository cartRepo;
    private UserRepository userRepo;
    private CartItemRepository cartItemRepo;
    private ProductRepository productRepo;

    @Autowired
    public CartService(CartRepository cartRepo, UserRepository userRepo, CartItemRepository cartItemRepo, ProductRepository productRepo) {
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
        this.cartItemRepo = cartItemRepo;
        this.productRepo = productRepo;
    }
    @Transactional
    public void addToCart(CartItemRequestDTO cartItemRequestDTO, String name) throws UserNotFoundException, ItemNotFoundException, ItemAlreadyExistsInCartException, InsufficientStockException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found with name: "+name);
        }
        Cart cart=cartRepo.findByUser(user);
        if(cart==null) {
            cart = new Cart();
            cart.setUser(user);
            cart = cartRepo.save(cart);
        }
        Product product=productRepo.findById(cartItemRequestDTO.getProductId()).orElse(null);
        if(product==null){
            throw new ItemNotFoundException("Product not found with ID: "+cartItemRequestDTO.getProductId());
        }

        CartItem cartItem=cartItemRepo.findByProductAndCart(product,cart);
        if(cartItem!=null){
            throw new ItemAlreadyExistsInCartException("Item already exists in cart with ID: "+cartItem.getId());
        }
        cartItem=new CartItem();
        if(product.getStock()<cartItemRequestDTO.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock for product with ID: "+cartItemRequestDTO.getProductId());
        }
        cartItem.setQuantity(cartItemRequestDTO.getQuantity());
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setPrice(cartItemRequestDTO.getQuantity() * product.getPrice());
        cartItemRepo.save(cartItem);
        cart.setTotalPrice(calculateTotal(cart));
        cartRepo.save(cart);
    }

    @Transactional
    public CartItemResponseDTO updateCartItem(CartItemRequestDTO updatedCartItem, String name) throws ItemNotFoundException, BadRequestException, ProductNotFoundException {
        User user=userRepo.findByName(name);
        Cart cart=cartRepo.findByUser(user);
        Product product=productRepo.findById(updatedCartItem.getProductId()).orElse(null);
        if(product==null){
            throw new ProductNotFoundException("Product not found with ID: "+updatedCartItem.getProductId());
        }
        CartItem cartItem=cartItemRepo.findByProductAndCart(product,cart);
        System.out.println("Price: "+cartItem.getPrice());
        System.out.println("Quantity: "+cartItem.getQuantity());
        System.out.println("Product ID: "+cartItem.getProduct().getId());
        System.out.println("CartId: "+cartItem.getCart().getId());
        if(updatedCartItem.getQuantity()<0){
            throw new BadRequestException("Quantity cannot be negative");
        }
        if(cartItem.getProduct().getStock() < updatedCartItem.getQuantity()){
            throw new BadRequestException("Insufficient stock for the requested quantity");
        }
        cartItem.setQuantity(updatedCartItem.getQuantity());
        cartItem.setPrice(cartItem.getQuantity() * product.getPrice());
        cartItem=cartItemRepo.save(cartItem);
        cart.setTotalPrice(calculateTotal(cart));
        cartRepo.save(cart);
        return convertToCartItemResponse(cartItem);

    }
    private double calculateTotal(Cart cart) {
        List<CartItem> cartItems = cartItemRepo.findAllByCart(cart);
        double totalPrice=0;
        for(CartItem cartItem:cartItems) {
            totalPrice+=cartItem.getPrice();
        }
        return totalPrice;
    }

    @Transactional
    public void deleteCartItem(Long prodId,String name) throws ItemNotFoundException {
        User user=userRepo.findByName(name);
        Cart cart=cartRepo.findByUser(user);
        Product product=productRepo.findById(prodId).orElse(null);
        CartItem cartItem=cartItemRepo.findByProductAndCart(product,cart);
        if(cartItem==null) {
            throw new ItemNotFoundException("Cart item not found with product ID: "+prodId);
        }
        cartItemRepo.delete(cartItem);
        cart.setTotalPrice(calculateTotal(cart));
        cartRepo.save(cart);
    }

    public List<CartItemResponseDTO> getCartItems(String name) throws UserNotFoundException, CartNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found with name: "+name);
        }
        Cart cart=cartRepo.findByUser(user);
        if(cart==null){
            throw new CartNotFoundException("Cart not found for user: "+name);
        }
        List<CartItem> cartItems=cartItemRepo.findAllByCart(cart);
        List<CartItemResponseDTO> cartItemDTOs=new ArrayList<>();
        for(CartItem cartItem:cartItems){
            CartItemResponseDTO cartItemResponseDTO=convertToCartItemResponse(cartItem);
            cartItemDTOs.add(cartItemResponseDTO);
        }
        return cartItemDTOs;
    }

    public CartItemResponseDTO convertToCartItemResponse(CartItem cartItem){
        CartItemResponseDTO cartItemResponseDTO=new CartItemResponseDTO();
        cartItemResponseDTO.setId(cartItem.getId());
        cartItemResponseDTO.setQuantity(cartItem.getQuantity());
        cartItemResponseDTO.setTotalPrice(cartItem.getPrice());
        ProductCartResponseDTO productCartResponseDTO=new ProductCartResponseDTO();
        productCartResponseDTO.setProductId(cartItem.getProduct().getId());
        productCartResponseDTO.setProductName(cartItem.getProduct().getName());
        productCartResponseDTO.setPrice(cartItem.getProduct().getPrice());
        productCartResponseDTO.setStock(cartItem.getProduct().getStock());
        CategoryResponseDTO categoryResponseDTO=new CategoryResponseDTO();
        categoryResponseDTO.setId(cartItem.getProduct().getCategory().getId());
        categoryResponseDTO.setName(cartItem.getProduct().getCategory().getName());
        categoryResponseDTO.setActive(cartItem.getProduct().getCategory().isActive());
        categoryResponseDTO.setDesc(cartItem.getProduct().getCategory().getDesc());
        productCartResponseDTO.setCategory(categoryResponseDTO);
        cartItemResponseDTO.setProduct(productCartResponseDTO);
        return cartItemResponseDTO;
    }
    @Transactional
    public void clearCart(String name) throws UserNotFoundException, CartNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found with name: "+name);
        }
        Cart cart=cartRepo.findByUser(user);
        if(cart==null){
            throw new CartNotFoundException("Cart not found for user: "+name);
        }
        user.setCart(null);
        userRepo.save(user);
        cartRepo.delete(cart);

    }
}
