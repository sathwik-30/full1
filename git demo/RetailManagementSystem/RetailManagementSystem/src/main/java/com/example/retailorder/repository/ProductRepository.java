package com.example.retailorder.repository;

import com.example.retailorder.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // 🔗 Category relationship
    List<Product> findByCategory_Id(Long categoryId);

    // 🔍 Search by name (case-insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);

    // 🔒 Check duplicate product code
    boolean existsByProductCode(String productCode);
}