package com.project.ecommerce.service;

import com.project.ecommerce.dto.OrderResponseDTO;
import com.project.ecommerce.entity.Order;
import com.project.ecommerce.entity.OrderItem;
import com.project.ecommerce.entity.Product;
import com.project.ecommerce.enums.OrderStatus;
import com.project.ecommerce.exception.OrderNotFoundException;
import com.project.ecommerce.repo.OrderItemRepository;
import com.project.ecommerce.repo.OrderRepository;
import com.project.ecommerce.repo.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminOrderService {
    private OrderRepository orderRepo;
    private ProductRepository productRepo;
    private OrderItemRepository orderItemRepo;
    private OrderService orderService;

    @Autowired
    public AdminOrderService(OrderRepository orderRepo, ProductRepository productRepo, OrderItemRepository orderItemRepo, OrderService orderService) {
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
        this.orderItemRepo = orderItemRepo;
        this.orderService = orderService;
    }
    public OrderResponseDTO getOrderById(Long orderId) throws OrderNotFoundException {
        Order order=orderRepo.findById(orderId).orElse(null);
        if(order==null){
            throw new OrderNotFoundException("Order not found with id: "+orderId);
        }
        return orderService.convertToResponse(order);
    }

    public List<OrderResponseDTO> getAllOrders() {
        List<Order> orders= orderRepo.findAll();
        List<OrderResponseDTO> orderResponseDTOs=new ArrayList<>();
        for(Order order:orders){
            orderResponseDTOs.add(orderService.convertToResponse(order));
        }
        return orderResponseDTOs;
    }

    public OrderResponseDTO updateOrderStatus(Long orderId, OrderStatus newStatus) throws OrderNotFoundException {
        Order order=orderRepo.findById(orderId).orElse(null);
        if(order==null){
            throw new OrderNotFoundException("Order not found with id: "+orderId);
        }
        order.setStatus(newStatus);
        return orderService.convertToResponse(orderRepo.save(order));
    }

    @Transactional
    public void cancelOrder(Long orderId) throws OrderNotFoundException {
        Order order=orderRepo.findById(orderId).orElse(null);
        if(order==null){
            throw new OrderNotFoundException("Order not found with id: "+orderId);
        }
        List<OrderItem> orderItems=orderItemRepo.findAllByOrder(order);
        for(OrderItem orderItem:orderItems){
            Product product=orderItem.getProduct();
            product.setStock(product.getStock()+orderItem.getQuantity());
            productRepo.save(product);
        }
        order.setStatus(OrderStatus.CANCELLED);
        orderRepo.save(order);
    }
}
