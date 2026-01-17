package com.owntech.shopping_cart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.OrderItem;
import com.owntech.shopping_cart.model.Product;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder(Order order);

    List<OrderItem> findByProduct(Product product);

    // Get trending products ordered by count of orders (most ordered first)
    @Query("SELECT oi.product FROM OrderItem oi GROUP BY oi.product ORDER BY COUNT(oi.product) DESC")
    List<Product> findTrendingProducts();

    // Get trending products with LIMIT and OFFSET for Load More functionality
    @Query(value = "SELECT p.* FROM product p JOIN (SELECT product_id, COUNT(*) as order_count FROM order_item GROUP BY product_id ORDER BY order_count DESC LIMIT :limit OFFSET :offset) oi ON p.id = oi.product_id", nativeQuery = true)
    List<Product> findTrendingProductsWithLimit(Integer limit, Integer offset);
}