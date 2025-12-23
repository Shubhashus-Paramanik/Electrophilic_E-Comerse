package com.owntech.shopping_cart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import com.owntech.shopping_cart.model.Cart;

import jakarta.transaction.Transactional;

public interface CartRepository extends JpaRepository<Cart, Long> {
public Cart findByProductIdAndUserId(Long productId,Long userId);
public Integer countByUserId(Long userId);
public List<Cart> findByUserId(Long userId); 
 @Modifying
@Transactional
public void deleteByUserId(Long userId);

// sort the cart product at it's fix position

    
}
