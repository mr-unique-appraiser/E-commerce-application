package com.project.ecommerce.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CartItemRequestDTO {
    @NotNull(message = "Product Id cannot be null")
    private Long productId;
    @Min(value = 1, message = "Quantity cannot be less than 1")
    private Integer quantity;
}
