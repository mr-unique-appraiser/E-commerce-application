package com.project.ecommerce.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AddressRequestDTO {
    @NotNull(message = "Street cannot be null")
    private String street;
    @NotNull(message = "City cannot be null")
    private String city;
    @NotNull(message = "State cannot be null")
    private String state;
    @NotNull(message = "Country cannot be null")
    private String country;
    @NotNull(message = "Pincode cannot be null")
    private String pincode;
}
