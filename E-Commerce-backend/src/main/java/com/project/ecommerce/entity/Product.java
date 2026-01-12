package com.project.ecommerce.entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Product {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	private String name;
	@Column(name="description")
	private String desc;
	private Double price;
	private Integer stock;
	private String imageName;
	private String imageType;
	@Lob
	private byte[] imageData;
	
	@ManyToOne
	@JoinColumn(name="category_id")
	private Category category;
	@OneToMany(mappedBy="product",cascade=CascadeType.ALL)
	private List<CartItem> cartItems;
	
	@OneToMany(mappedBy="product",cascade=CascadeType.ALL)
	private List<OrderItem> orderItems;
	private LocalDate createdAt;
	
}
