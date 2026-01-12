package com.project.ecommerce.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.ecommerce.entity.Category;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDTO {

    private Long id;
    private String name;
    private String desc;
    private double price;
    private int stock;
    private String imageName;
    private String imageType;
    @Lob
    @JsonIgnore
    private byte[] imageData;
    private CategoryResponseDTO category;
    private LocalDate createdAt;
}
