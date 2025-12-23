package com.owntech.shopping_cart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.ProductOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductOrderRepository extends JpaRepository<ProductOrder,Long>{

   List<ProductOrder> findByUserId(Long userId);

   List<ProductOrder> findByUserIdOrderByOrderDateDesc(Long userId);
// for the order new show sorted

   ProductOrder findByOrderId(String orderId);
   List<ProductOrder> findByStatusContainingIgnoreCase(String status);
   //FIND BY PRODUCT ID
List<ProductOrder> findByProduct_Id(Long productId);

   // Get trending products ordered by count of orders (most ordered first)
   @Query("SELECT po.product FROM ProductOrder po GROUP BY po.product ORDER BY COUNT(po.product) DESC")
   List<Product> findTrendingProducts();
    
   // Get trending products with LIMIT and OFFSET for Load More functionality
   @Query(value = "SELECT p.* FROM product p JOIN (SELECT product_id, COUNT(*) as order_count FROM product_order GROUP BY product_id ORDER BY order_count DESC LIMIT :limit OFFSET :offset) po ON p.id = po.product_id", nativeQuery = true)
   List<Product> findTrendingProductsWithLimit(Integer limit, Integer offset);
    


   // show the sort admin orders view
   Page<ProductOrder> findAllByOrderByOrderDateDesc(Pageable pageable);
}
