package com.project.ecommerce.service;

import com.project.ecommerce.dto.AddressResponseDTO;
import com.project.ecommerce.dto.OrderResponseDTO;
import com.project.ecommerce.dto.UserResponseDTO;
import com.project.ecommerce.entity.*;
import com.project.ecommerce.enums.OrderStatus;
import com.project.ecommerce.exception.AddressNotFoundException;
import com.project.ecommerce.exception.CartNotFoundException;
import com.project.ecommerce.exception.OrderNotFoundException;
import com.project.ecommerce.exception.UserNotFoundException;
import com.project.ecommerce.repo.*;
import jakarta.transaction.Transactional;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private OrderRepository orderRepo;
    private UserRepository userRepo;
    private CartRepository cartRepo;
    private CartItemRepository cartItemRepo;
    private AddressRepository addressRepo;
    private OrderItemRepository orderItempRepo;
    private ProductRepository productRepo;

    @Autowired
    public OrderService(OrderRepository orderRepository, UserRepository userRepo, CartRepository cartRepo, CartItemRepository cartItemRepo, AddressRepository addressRepo, OrderItemRepository orderItempRepo, ProductRepository productRepo) {
        this.orderRepo = orderRepository;
        this.userRepo = userRepo;
        this.cartRepo = cartRepo;
        this.cartItemRepo = cartItemRepo;
        this.addressRepo = addressRepo;
        this.orderItempRepo = orderItempRepo;
        this.productRepo = productRepo;
    }

    @Transactional
    public OrderResponseDTO placeOrder(Long addressId, String username) throws AddressNotFoundException, CartNotFoundException {
        User user=userRepo.findByName(username);
        Cart cart=cartRepo.findByUser(user);
        if(cart==null){
            throw new CartNotFoundException("Cart not found for user: "+username);
        }
        List<Address> addresses=addressRepo.findAllByUser(user);
        Address address=null;
        for(Address temp:addresses){
            if(temp.getId().equals(addressId)){
                address=temp;
                break;
            }
        }
        if(address==null){
            throw new AddressNotFoundException("Address not found with id: "+addressId+" for user:"+username);
        }
        List<CartItem> cartItems=cartItemRepo.findAllByCart(cart);
        Order order=new Order();
        order.setUser(user);
        order.setOrderDate(LocalDate.now());
        order.setAddress(address);
        order=orderRepo.save(order);
        double totalPrice=0;
        for(CartItem cartItem:cartItems){
            OrderItem orderItem=new OrderItem();
            Product product=cartItem.getProduct();
            product.setStock(product.getStock()-cartItem.getQuantity());
            productRepo.save(product);
            orderItem.setProduct(product);
            orderItem.setOrder(order);
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            totalPrice+=(cartItem.getPrice());
            orderItempRepo.save(orderItem);
        }
        order.setStatus(OrderStatus.PLACED);
        order.setTotalAmount(totalPrice);

        cartRepo.delete(cart);
        user.setCart(null);
        userRepo.save(user);
        return convertToResponse(orderRepo.save(order));
    }

    public OrderResponseDTO convertToResponse(Order order) {
        OrderResponseDTO orderResponseDTO=new OrderResponseDTO();
        orderResponseDTO.setId(order.getId());
        UserResponseDTO userResponseDTO=new UserResponseDTO();
            userResponseDTO.setId(order.getUser().getId());
            userResponseDTO.setName(order.getUser().getName());
            userResponseDTO.setEmail(order.getUser().getEmail());
        orderResponseDTO.setUser(userResponseDTO);
        AddressResponseDTO addressResponseDTO=new AddressResponseDTO();
            addressResponseDTO.setId(order.getAddress().getId());
            addressResponseDTO.setName(order.getAddress().getFullName());
            addressResponseDTO.setStreet(order.getAddress().getStreet());
            addressResponseDTO.setCity(order.getAddress().getCity());
            addressResponseDTO.setState(order.getAddress().getState());
            addressResponseDTO.setCountry(order.getAddress().getCountry());
            addressResponseDTO.setPincode(order.getAddress().getPincode());
        orderResponseDTO.setAddress(addressResponseDTO);
        orderResponseDTO.setTotalPrice(order.getTotalAmount());
        orderResponseDTO.setOrderDate(order.getOrderDate());
        orderResponseDTO.setOrderStatus(order.getStatus());
        return orderResponseDTO;
    }

    public OrderResponseDTO getOrderById(Long orderId,String username) throws UserNotFoundException, OrderNotFoundException {
        User user=userRepo.findByName(username);
        if(user==null){
            throw new UserNotFoundException("User not found with name: "+username);
        }
        List<Order> orders=orderRepo.findAllByUser(user);
        for(Order order:orders){
            if(order.getId().equals(orderId)){
                return convertToResponse(order);
            }
        }
        throw new OrderNotFoundException("Order not found with with id: "+orderId+" for specified user");
    }

    public List<OrderResponseDTO> getAllOrdersByUser(String name) throws UserNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found with username :"+ name);
        }
        List<Order> orders= orderRepo.findAllByUser(user);
        List<OrderResponseDTO> orderResponseDTOs=new ArrayList<>();
        for(Order order:orders){
            orderResponseDTOs.add(convertToResponse(order));
        }
        return orderResponseDTOs;
    }

    @Transactional
    public void cancelOrder(Long orderId, String name) throws UserNotFoundException, OrderNotFoundException {
        User user=userRepo.findByName(name);
        if(user==null){
            throw new UserNotFoundException("User not found with name: "+name);
        }
        List<Order> orders=orderRepo.findAllByUser(user);
        Order result=null;
        for(Order order:orders){
            if(order.getId().equals(orderId)){
                result=order;
                break;
            }
        }
        if(result==null){
            throw new OrderNotFoundException("Order not found with id: "+orderId);
        }
        result.setStatus(OrderStatus.CANCELLED);
        List<OrderItem> orderItems=orderItempRepo.findAllByOrder(result);
        for(OrderItem orderItem:orderItems){
            Product product=orderItem.getProduct();
            product.setStock(product.getStock()+orderItem.getQuantity());
            productRepo.save(product);
            orderItempRepo.delete(orderItem);
        }
        orderRepo.save(result);
    }
}
