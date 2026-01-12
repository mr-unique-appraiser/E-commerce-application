package com.project.ecommerce.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.ecommerce.enums.RoleType;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Role {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	private RoleType roleName;
	@OneToMany(mappedBy="role")
	@JsonIgnore
	private List<User> users;
}
