package com.project.ecommerce.repo;

import com.project.ecommerce.entity.Category;
import com.project.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long>{
    List<Product> findByNameContainingOrDescContaining(String keyword, String keyword1);

    List<Product> findAllByCategory(Category category);
}
