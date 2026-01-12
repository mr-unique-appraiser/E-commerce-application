package com.project.ecommerce.entity;

import java.time.LocalDate;
import java.util.List;

import com.project.ecommerce.enums.OrderStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name="order_table")
@AllArgsConstructor
@NoArgsConstructor
public class Order {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	@JoinColumn(name="user_id")
	private User user;
	
	@OneToMany(mappedBy="order",cascade= CascadeType.ALL)
	private List<OrderItem> orderItems;
	@ManyToOne
	@JoinColumn(name="address_id")
	private Address address;
	private double totalAmount;
	private OrderStatus status;
	private LocalDate orderDate;

}
