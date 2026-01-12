package com.project.ecommerce.service;

import com.project.ecommerce.dto.CategoryResponseDTO;
import com.project.ecommerce.dto.ProductRequestDTO;
import com.project.ecommerce.dto.ProductResponseDTO;
import com.project.ecommerce.entity.Category;
import com.project.ecommerce.entity.Product;
import com.project.ecommerce.exception.CategoryNotFoundException;
import com.project.ecommerce.exception.ProductNotFoundException;
import com.project.ecommerce.repo.CategoryRepository;
import com.project.ecommerce.repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    private ProductRepository productRepo;
    private CategoryRepository categoryRepo;

    @Autowired
    public ProductService(ProductRepository productRepo, CategoryRepository categoryRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }

    public ProductResponseDTO getProductById(long id) throws ProductNotFoundException {
        Product product=productRepo.findById(id).orElse(null);
        if(product==null){
            throw new ProductNotFoundException("Product doesn't exists with id :"+id);
        }
        return convertToResponse(product);
    }

    public List<ProductResponseDTO> getAllProducts() {
        List<Product> products=productRepo.findAll();
        List<ProductResponseDTO> productResponseDTOs=new ArrayList<>();
        for(Product product:products){
            productResponseDTOs.add(convertToResponse(product));
        }
        return productResponseDTOs;
    }

    public ProductResponseDTO convertToResponse(Product product) {
        ProductResponseDTO productResponseDTO=new ProductResponseDTO();
        productResponseDTO.setId(product.getId());
        productResponseDTO.setName(product.getName());
        productResponseDTO.setDesc(product.getDesc());
        productResponseDTO.setImageName(product.getImageName());
        productResponseDTO.setImageType(product.getImageType());
        productResponseDTO.setPrice(product.getPrice());
        productResponseDTO.setStock(product.getStock());
        CategoryResponseDTO categoryResponseDTO=new CategoryResponseDTO();
        categoryResponseDTO.setId(product.getCategory().getId());
        categoryResponseDTO.setName(product.getCategory().getName());
        categoryResponseDTO.setActive(product.getCategory().isActive());
        categoryResponseDTO.setDesc(product.getCategory().getDesc());
        productResponseDTO.setCategory(categoryResponseDTO);
        productResponseDTO.setCreatedAt(product.getCreatedAt());
        return productResponseDTO;
    }

    public void addProduct(Product product, MultipartFile imageFile) throws IOException, CategoryNotFoundException {
        Category category = product.getCategory();
        category = categoryRepo.findByName(category.getName());
        if (category == null) {
            throw new CategoryNotFoundException("Category doesn't exists with name :" + category.getName());
        }
        product.setCategory(category);
        if (imageFile != null){
            product.setImageName(imageFile.getOriginalFilename());
            product.setImageType(imageFile.getContentType());
            product.setImageData(imageFile.getBytes());
    }
        product.setCreatedAt(LocalDate.now());
        productRepo.save(product);
    }
    public ProductResponseDTO updateProduct(long id,Product updateProd,MultipartFile imageFile) throws ProductNotFoundException, IOException {
        Product product=productRepo.findById(id).orElse(null);
        if(product==null){
            throw new ProductNotFoundException("Product doesn't exists with id :"+id);
        }
        if(updateProd.getName()!=null) product.setName(updateProd.getName());
        if(updateProd.getPrice()!=null) product.setPrice(updateProd.getPrice());
        if(updateProd.getCategory()!=null) product.setCategory(updateProd.getCategory());
        if(updateProd.getDesc()!=null) product.setDesc(updateProd.getDesc());
        if(updateProd.getStock()!=null) product.setStock(updateProd.getStock());
        if(imageFile!=null){
            product.setImageName(imageFile.getOriginalFilename());
            product.setImageType(imageFile.getContentType());
            product.setImageData(imageFile.getBytes());
        }
        return convertToResponse(productRepo.save(product));
    }

    public void deleteProduct(long id) throws ProductNotFoundException{
        Product product=productRepo.findById(id).orElse(null);
        if(product==null){
            throw new ProductNotFoundException("Product doesn't exists with id :"+id);
        }
        productRepo.delete(product);
    }

    public List<ProductResponseDTO> searchProduct(String keyword) {
        List<Product> products= productRepo.findByNameContainingOrDescContaining(keyword,keyword);
        List<ProductResponseDTO> productResponseDTOs=new ArrayList<>();
        for(Product product:products){
            productResponseDTOs.add(convertToResponse(product));
        }
        return productResponseDTOs;
    }

    public List<ProductResponseDTO> getProductsByCategory(long categoryId) throws CategoryNotFoundException {
        Category category=categoryRepo.findById(categoryId).orElse(null);
        if(category==null){
            throw new CategoryNotFoundException("Category doesn't exists with id :"+categoryId);
        }
        List<Product> products=productRepo.findAllByCategory(category);
        List<ProductResponseDTO> productResponseDTOs=new ArrayList<>();
        for(Product product:products){
            productResponseDTOs.add(convertToResponse(product));
        }
        return productResponseDTOs;
    }

    public Product convertToProduct(ProductRequestDTO productRequestDTO) throws CategoryNotFoundException {
        Product product=new Product();
        product.setName(productRequestDTO.getName());
        product.setDesc(productRequestDTO.getDesc());
        product.setPrice(productRequestDTO.getPrice());
        product.setStock(productRequestDTO.getStock());
        Long categoryId=productRequestDTO.getCategoryId();
        if(categoryId!=null) {
            Category category = categoryRepo.findById(categoryId).orElse(null);
            if (category == null) {
                throw new CategoryNotFoundException("Category doesn't exists with id :" + productRequestDTO.getCategoryId());
            }
            product.setCategory(category);
        }
        return product;
    }
}
