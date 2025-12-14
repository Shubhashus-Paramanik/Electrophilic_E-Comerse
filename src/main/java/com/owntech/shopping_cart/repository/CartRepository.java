package com.owntech.shopping_cart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.owntech.shopping_cart.model.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
public Cart findByProductIdAndUserId(Long productId,Long userId);
public Integer countByUserId(Long userId);
public List<Cart> findByUserId(Long userId); 

    
}
