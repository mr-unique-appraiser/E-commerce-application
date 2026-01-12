package com.project.ecommerce.controller;

import com.project.ecommerce.dto.OrderRequestDTO;
import com.project.ecommerce.dto.OrderResponseDTO;
import com.project.ecommerce.entity.Address;
import com.project.ecommerce.entity.Order;
import com.project.ecommerce.entity.OrderItem;
import com.project.ecommerce.exception.AddressNotFoundException;
import com.project.ecommerce.exception.CartNotFoundException;
import com.project.ecommerce.exception.OrderNotFoundException;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@PreAuthorize("hasRole('USER')")
public class OrderController {

    private OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("")
    public ResponseEntity<OrderResponseDTO> placeOrder(@RequestBody OrderRequestDTO orderRequestDTO, Authentication authentication) throws AddressNotFoundException, CartNotFoundException {
       OrderResponseDTO orderResponseDTO= orderService.placeOrder(orderRequestDTO.getAddressId(), authentication.getName());
        return new ResponseEntity<>(orderResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long orderId, Authentication authentication) throws UserNotFoundException, OrderNotFoundException {
        OrderResponseDTO order=orderService.getOrderById(orderId,authentication.getName());
        return new ResponseEntity<>(order,HttpStatus.OK);
    }

    @GetMapping("")
    public ResponseEntity<List<OrderResponseDTO>> getAllOrdersByUser(Authentication authentication) throws UserNotFoundException {
        List<OrderResponseDTO> orders=orderService.getAllOrdersByUser(authentication.getName());
        return new ResponseEntity<>(orders,HttpStatus.OK);
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<String> cancelOrder(@PathVariable Long orderId, Authentication authentication) throws UserNotFoundException, OrderNotFoundException {
        orderService.cancelOrder(orderId, authentication.getName());
        return new ResponseEntity<>("Order Cancelled", HttpStatus.OK);
    }
}
