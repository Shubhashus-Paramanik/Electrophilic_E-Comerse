package com.owntech.shopping_cart.service;

import java.io.UnsupportedEncodingException;
import java.util.List;

import org.springframework.data.domain.Page;

import com.owntech.shopping_cart.model.OrderRequest;
import com.owntech.shopping_cart.model.ProductOrder;

import jakarta.mail.MessagingException;

public interface OrderService {
     public void saveOrder(Long userId,OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException;
     public void saveOrderNow(Long userId,OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException;
     public List<ProductOrder> getOrderByUser(Long userId);
     public ProductOrder updateOrderStatus(Long id,String status);
     public List<ProductOrder> getAllOrders();
      public ProductOrder getOrderByOrderId(String orderId);
      List<ProductOrder> getOrdersByStatus(String status);
     public Page<ProductOrder> getAllOrdersPagination(Integer pageNo,Integer pageSize);
     ///find by product id
List<ProductOrder> getOrdersByProductId(Long productId);

//show the  sort user orders
public List<ProductOrder> getOrderByUsersort(Long userId);
// show  sort admin orders
Page<ProductOrder> getAllOrdersSorted(Integer pageNo, Integer pageSize);

}
