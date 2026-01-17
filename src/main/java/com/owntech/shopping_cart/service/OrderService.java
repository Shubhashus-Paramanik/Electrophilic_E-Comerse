package com.owntech.shopping_cart.service;

import java.io.UnsupportedEncodingException;
import java.util.List;

import org.springframework.data.domain.Page;

import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.OrderItem;
import com.owntech.shopping_cart.model.OrderRequest;

import jakarta.mail.MessagingException;

public interface OrderService {
     public void saveOrder(Long userId,OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException;
     public void saveOrderNow(Long userId,OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException;

     // New methods for Order and OrderItem entities
     public List<Order> getOrdersByUser(Long userId);
     public Order getOrderById(Long orderId);
     public Order getOrderByOrderId(String orderId);
     public Order updateOrderStatusByOrderId(String orderId, String status);
     public List<Order> getAllOrdersNew();
     public Page<Order> getAllOrdersPaginationNew(Integer pageNo, Integer pageSize);
     public List<OrderItem> getOrderItemsByOrder(Order order);
     Page<Order> getOrdersByStatusPagination(String status, Integer pageNo, Integer pageSize);

}
