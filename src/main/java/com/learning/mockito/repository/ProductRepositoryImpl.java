package com.learning.mockito.repository;

import com.learning.mockito.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of ProductRepository.
 * Uses EntityManager for database operations with Hibernate 6.5.2
 */
@Repository
@Transactional
public class ProductRepositoryImpl implements ProductRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Product save(Product product) {
        if (product.getId() == null) {
            entityManager.persist(product);
            return product;
        } else {
            return entityManager.merge(product);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        Product product = entityManager.find(Product.class, id);
        return Optional.ofNullable(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        TypedQuery<Product> query = entityManager.createQuery(
            "SELECT p FROM Product p ORDER BY p.name", Product.class);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByCategory(String category) {
        TypedQuery<Product> query = entityManager.createQuery(
            "SELECT p FROM Product p WHERE p.category = :category ORDER BY p.name", 
            Product.class);
        query.setParameter("category", category);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByActiveTrue() {
        TypedQuery<Product> query = entityManager.createQuery(
            "SELECT p FROM Product p WHERE p.active = true ORDER BY p.name", 
            Product.class);
        return query.getResultList();
    }

    @Override
    public void deleteById(Long id) {
        Product product = entityManager.find(Product.class, id);
        if (product != null) {
            entityManager.remove(product);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(p) FROM Product p WHERE p.id = :id", Long.class);
        query.setParameter("id", id);
        return query.getSingleResult() > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(p) FROM Product p", Long.class);
        return query.getSingleResult();
    }
}
