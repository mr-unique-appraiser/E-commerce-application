package com.project.ecommerce.dto;

import com.project.ecommerce.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {
    private Long id;
    private UserResponseDTO user;
    private AddressResponseDTO address;
    private double totalPrice;
    private OrderStatus orderStatus;
    private LocalDate orderDate;
}
