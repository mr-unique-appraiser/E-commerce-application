package com.project.ecommerce.controller;

import java.util.List;

import com.project.ecommerce.dto.CategoryRequestDTO;
import com.project.ecommerce.dto.CategoryResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ecommerce.entity.Category;
import com.project.ecommerce.exception.CategoryAlreadyExistsException;
import com.project.ecommerce.exception.CategoryNotFoundException;
import com.project.ecommerce.service.CategoryService;

@RestController
@RequestMapping("/api/v1/category")
public class CategoryController {
	@Autowired
	private CategoryService categoryService;

	@GetMapping("")
	public ResponseEntity<List<Category>> getAllCategories(){
		return new ResponseEntity<>(categoryService.getAllCategories(),HttpStatus.OK);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Category> getCategoryById(@PathVariable long id) throws CategoryNotFoundException{
		Category category=categoryService.getCategoryById(id);
		return new ResponseEntity<>(category,HttpStatus.OK);
	}
	
	@PostMapping("")
	public ResponseEntity<CategoryResponseDTO> addCategory(@RequestBody @Valid CategoryRequestDTO categoryRequestDTO) throws CategoryAlreadyExistsException{
		Category category=categoryService.convertToCategory(categoryRequestDTO);
		CategoryResponseDTO cat=categoryService.addCategory(category);
		return new ResponseEntity<>(cat, HttpStatus.CREATED);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<CategoryResponseDTO> updateCatgory(@PathVariable long id, @RequestBody CategoryRequestDTO updateCat) throws CategoryNotFoundException{
		Category category=categoryService.convertToCategory(updateCat);
		CategoryResponseDTO cat=categoryService.updateCategory(id,category);
		return new ResponseEntity<>(cat, HttpStatus.OK);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteCategory(@PathVariable long id) throws CategoryNotFoundException{
		categoryService.deleteCategory(id);
		return new ResponseEntity<>("Deleted Successfully",HttpStatus.OK);
	}
}
