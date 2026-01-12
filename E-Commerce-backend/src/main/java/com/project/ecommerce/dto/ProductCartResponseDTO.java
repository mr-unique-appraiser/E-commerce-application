package com.project.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProductCartResponseDTO {
    private Long productId;
    private String productName;
    private double price;
    private int stock;
    private CategoryResponseDTO category;

}
