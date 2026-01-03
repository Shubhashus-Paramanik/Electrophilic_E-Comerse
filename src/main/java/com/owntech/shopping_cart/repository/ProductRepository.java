package com.owntech.shopping_cart.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.owntech.shopping_cart.model.Product;

public interface ProductRepository extends JpaRepository<Product,Long> {

  List<Product> findByIsActiveTrue();

  List<Product> findByCategory(String category);
  List<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2);
  // that means if any one search product by name/ title.category then he found the product

  Page<Product> findByIsActiveTrue(Pageable pageable);

  Page<Product> findByCategory(Pageable pageable, String category);

  Page<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2, Pageable pageable);

  Page<Product> findByisActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2,
        Pageable pageable);

  // Price range queries (using discounted selling price)
  Page<Product> findByIsActiveTrueAndDiscountPriceBetween(Double min, Double max, Pageable pageable);

  Page<Product> findByCategoryAndIsActiveTrueAndDiscountPriceBetween(String category, Double min, Double max,
      Pageable pageable);

    
}
