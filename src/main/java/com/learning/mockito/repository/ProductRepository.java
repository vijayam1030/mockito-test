package com.learning.mockito.repository;

import com.learning.mockito.entity.Product;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Product entity operations.
 * This follows the Repository pattern for data access.
 */
public interface ProductRepository {
    
    Product save(Product product);
    
    Optional<Product> findById(Long id);
    
    List<Product> findAll();
    
    List<Product> findByCategory(String category);
    
    List<Product> findByActiveTrue();
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
    
    long count();
}
