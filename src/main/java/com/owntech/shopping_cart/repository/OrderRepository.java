package com.owntech.shopping_cart.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.UserDtls;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(UserDtls user);

    List<Order> findByUserOrderByOrderDateDesc(UserDtls user);

    Order findByOrderId(String orderId);

    List<Order> findByStatusContainingIgnoreCase(String status);

    List<Order> findAllByOrderByOrderDateDesc();

    Page<Order> findAllByOrderByOrderDateDesc(Pageable pageable);
    Page<Order> findByStatusOrderByOrderDateDesc(String status, Pageable pageable);

}