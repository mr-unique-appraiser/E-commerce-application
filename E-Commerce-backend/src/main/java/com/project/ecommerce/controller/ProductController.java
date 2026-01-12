package com.project.ecommerce.controller;

import com.project.ecommerce.dto.ProductRequestDTO;
import com.project.ecommerce.dto.ProductResponseDTO;
import com.project.ecommerce.entity.Category;
import com.project.ecommerce.entity.Product;
import com.project.ecommerce.exception.CategoryNotFoundException;
import com.project.ecommerce.exception.ProductNotFoundException;
import com.project.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping()
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts(){
        return new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable long id) throws ProductNotFoundException {
        ProductResponseDTO productResponseDTO=productService.getProductById(id);
        return new ResponseEntity<>(productResponseDTO,HttpStatus.OK);
    }

    @PostMapping()
    public ResponseEntity<String> addProduct(@RequestPart @Valid ProductRequestDTO productRequestDTO, @RequestPart(required=true) MultipartFile imageFile) throws IOException, CategoryNotFoundException {
        Product product=productService.convertToProduct(productRequestDTO);
        productService.addProduct(product,imageFile);
        return new ResponseEntity<>("Product Added", HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateCatgory(@PathVariable long id, @RequestPart ProductRequestDTO updateProduct,@RequestPart(required = false) MultipartFile imageFile) throws ProductNotFoundException, IOException, CategoryNotFoundException {
        Product product=productService.convertToProduct(updateProduct);
        ProductResponseDTO productResponseDTO=null;
        if(imageFile==null)
            productResponseDTO=productService.updateProduct(id,product,null);
        else
            productResponseDTO=productService.updateProduct(id,product,imageFile);
        return new ResponseEntity<>(productResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable long id) throws ProductNotFoundException{
        productService.deleteProduct(id);
        return new ResponseEntity<>("Deleted Successfully",HttpStatus.OK);
    }

    @GetMapping("/{productId}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable int productId) throws ProductNotFoundException {
        ProductResponseDTO productResponseDTO=productService.getProductById(productId);
        if(productResponseDTO==null)
            throw new ProductNotFoundException("Product not found with id: "+productId);
        return new ResponseEntity<>(productResponseDTO.getImageData(), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProduct(@RequestParam String keyword) {
        List<ProductResponseDTO> products=productService.searchProduct(keyword);
        return new ResponseEntity<>(products,HttpStatus.OK);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(@PathVariable long categoryId) throws CategoryNotFoundException {
        List<ProductResponseDTO> products=productService.getProductsByCategory(categoryId);
        return new ResponseEntity<>(products,HttpStatus.OK);
    }


}
