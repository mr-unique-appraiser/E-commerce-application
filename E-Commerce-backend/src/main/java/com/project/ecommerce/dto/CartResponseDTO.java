package com.project.ecommerce.dto;

import com.project.ecommerce.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CartResponseDTO {
    private Long id;
    private String userName;
    private double totalPrice;
}
