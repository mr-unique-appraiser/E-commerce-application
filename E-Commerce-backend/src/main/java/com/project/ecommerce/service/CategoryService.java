package com.project.ecommerce.service;

import java.util.List;

import com.project.ecommerce.dto.CategoryRequestDTO;
import com.project.ecommerce.dto.CategoryResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.ecommerce.entity.Category;
import com.project.ecommerce.exception.CategoryAlreadyExistsException;
import com.project.ecommerce.exception.CategoryNotFoundException;
import com.project.ecommerce.repo.CategoryRepository;

@Service
public class CategoryService {

	private CategoryRepository categoryRepo;

	@Autowired
	public CategoryService(CategoryRepository categoryRepo) {
		this.categoryRepo=categoryRepo;
	}
	public List<Category> getAllCategories() {
		return categoryRepo.findAll();
	}

	public CategoryResponseDTO addCategory(Category category) throws CategoryAlreadyExistsException {
		// TODO Auto-generated method stub
		Category cat=categoryRepo.findByName(category.getName());
		if(cat!=null) {
			throw new CategoryAlreadyExistsException("Category already exists");
		}
		return convertToCategoryResponse(categoryRepo.save(category));
	}

	public CategoryResponseDTO convertToCategoryResponse(Category category) {
		CategoryResponseDTO cat=new CategoryResponseDTO();
		cat.setId(category.getId());
		cat.setName(category.getName());
		cat.setDesc(category.getDesc());
		cat.setActive(category.isActive());
		return cat;

	}

	public Category getCategoryById(long id) throws CategoryNotFoundException {
		// TODO Auto-generated method stub
		Category category=categoryRepo.findById(id).orElse(null);
		if(category==null) {
			throw new CategoryNotFoundException("Category doesn't exists with id: "+id);
		}
		return category;
	}

	public CategoryResponseDTO updateCategory(long id, Category updateCat) throws CategoryNotFoundException {
		// TODO Auto-generated method stub
		Category category=categoryRepo.findById(id).orElse(null);
		if(category==null) {
			throw new CategoryNotFoundException("Category doesn't exists with id: "+id);
		}
		if(updateCat.getName()!=null) category.setName(updateCat.getName());
		if(updateCat.getDesc()!=null) category.setDesc(updateCat.getDesc());
		if(updateCat.isActive()) category.setActive(true);
		else category.setActive(false);

		category=categoryRepo.save(category);
		return convertToCategoryResponse(category);
		
	}

	public void deleteCategory(long id) throws CategoryNotFoundException {
		// TODO Auto-generated method stub
		Category category=categoryRepo.findById(id).orElse(null);
		if(category==null) {
			throw new CategoryNotFoundException("Category not found with id: "+id);
		}
		categoryRepo.delete(category);
	}

	public Category convertToCategory(CategoryRequestDTO categoryRequestDTO) {
		Category category=new Category();
		category.setName(categoryRequestDTO.getName());
		category.setDesc(categoryRequestDTO.getDesc());
		category.setActive(categoryRequestDTO.isActive());
		return category;
	}
}
