package com.owntech.shopping_cart.service.impl;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.owntech.shopping_cart.event.BuyNowOrderPlacedEvent;
import com.owntech.shopping_cart.event.CartOrderPlacedEvent;
import com.owntech.shopping_cart.model.Cart;
import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.OrderAddress;
import com.owntech.shopping_cart.model.OrderItem;
import com.owntech.shopping_cart.model.OrderRequest;
import com.owntech.shopping_cart.model.OrderType;
import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.CartRepository;
import com.owntech.shopping_cart.repository.OrderItemRepository;
import com.owntech.shopping_cart.repository.OrderRepository;
import com.owntech.shopping_cart.repository.UserRepository;
import com.owntech.shopping_cart.service.OrderService;
import com.owntech.shopping_cart.service.ProductService;
import com.owntech.shopping_cart.util.CommonUtil;
import com.owntech.shopping_cart.util.OrderStatus;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;


@Service
public class OrderServiceImpl implements OrderService{
  

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CommonUtil commonUtil;
    @Autowired 
    private ProductService productService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public void saveOrder(Long userId,OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException {
       List<Cart> carts= cartRepository.findByUserId(userId);

       if (carts == null || carts.isEmpty()) {
    throw new RuntimeException("Cannot place order. Cart is empty.");
       }


       
 /* =====================================================
       1️⃣ STOCK VALIDATION (NO DB CHANGES HERE)
       ===================================================== */
    for (Cart cart : carts) {
        Product product = cart.getProduct();

        if (product.getStock() < cart.getQuantity()) {
            throw new RuntimeException(
                "Not enough stock for " + product.getTitle()
            );
        }
    }

/* =====================================================
       2️⃣ STOCK DEDUCTION + ORDER CREATION
       ===================================================== */
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        // Create Order entity
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setOrderDate(LocalDate.now());
        order.setUser(carts.get(0).getUser());
        order.setStatus(OrderStatus.IN_PROGRESS.getName());
        order.setPaymentType(orderRequest.getPaymentType());
        order.setOrderType(OrderType.CART);

        // Create OrderAddress
        OrderAddress address = new OrderAddress();
        address.setFirstName(orderRequest.getFirstName());
        address.setEmail(orderRequest.getEmail());
        address.setMobileNo(orderRequest.getMobileNo());
        address.setAddress(orderRequest.getAddress());
        address.setLandmark(orderRequest.getLandmark());
        address.setCity(orderRequest.getCity());
        address.setState(orderRequest.getState());
        address.setPincode(orderRequest.getPincode());
        order.setOrderAddress(address);

        // Create OrderItems
        for(Cart cart : carts){
            Product product = cart.getProduct();

            // Reduce stock
            product.setStock(product.getStock() - cart.getQuantity());
            productService.saveProduct(product);

            // Create OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cart.getProduct());
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setPrice(cart.getProduct().getDiscountPrice());
            orderItems.add(orderItem);

            // Calculate total
            totalAmount += cart.getProduct().getDiscountPrice() * cart.getQuantity();
        }
        if (totalAmount<499) {
            totalAmount += 49;
            
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        // Save the order (cascade will save orderItems)
        Order savedOrder = orderRepository.save(order);

        // 🧹 CLEAR CART AFTER SUCCESSFUL ORDER
        cartRepository.deleteByUserId(userId);

        // Publish event
        eventPublisher.publishEvent(
            new CartOrderPlacedEvent(savedOrder.getUser(), List.of(savedOrder))
        );
    }

//this is for the buy now feature
@Transactional
    @Override
    public void saveOrderNow(Long userId,OrderRequest orderRequest)
        throws UnsupportedEncodingException, MessagingException {

          int qty = orderRequest.getQuantity();
         Product product= productService.getProductById(orderRequest.getProductId());

         if (product.getStock() < qty) {
                throw new RuntimeException("Out of stock");
        }

        // Reduce stock
        product.setStock(product.getStock() - qty);
        productService.saveProduct(product);

        // Create Order entity
        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setOrderDate(LocalDate.now());
        Optional<UserDtls> user = userRepository.findById(userId);
        order.setUser(user.get());
        order.setStatus(OrderStatus.IN_PROGRESS.getName());
        order.setPaymentType(orderRequest.getPaymentType());
        order.setOrderType(OrderType.BUY_NOW);

        // Create OrderAddress
        OrderAddress address = new OrderAddress();
        address.setFirstName(orderRequest.getFirstName());
        address.setEmail(orderRequest.getEmail());
        address.setMobileNo(orderRequest.getMobileNo());
        address.setAddress(orderRequest.getAddress());
        address.setLandmark(orderRequest.getLandmark());
        address.setCity(orderRequest.getCity());
        address.setState(orderRequest.getState());
        address.setPincode(orderRequest.getPincode());
        order.setOrderAddress(address);

        // Create OrderItem
        OrderItem orderItem = new OrderItem();
        double totalAmount=product.getDiscountPrice() * qty;

        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(qty);
        orderItem.setPrice(product.getDiscountPrice());

        order.setOrderItems(List.of(orderItem));
if(totalAmount>=499){
        order.setTotalAmount(totalAmount);
}
else{
        order.setTotalAmount(product.getDiscountPrice() * qty + 49);
}

        // Save the order
        Order savedOrder = orderRepository.save(order);

        // Publish event
        eventPublisher.publishEvent(
            new BuyNowOrderPlacedEvent(savedOrder)
        );
    }

    

// New methods for Order and OrderItem entities
@Override
public List<Order> getOrdersByUser(Long userId) {
    Optional<UserDtls> user = userRepository.findById(userId);
    if (user.isPresent()) {
        return orderRepository.findByUserOrderByOrderDateDesc(user.get());
    }
    return new ArrayList<>();
}

@Override
public Order getOrderById(Long orderId) {
    Optional<Order> order = orderRepository.findById(orderId);
    return order.orElse(null);
}

@Override
public Order getOrderByOrderId(String orderId) {
    return orderRepository.findByOrderId(orderId);
}

@Transactional
@Override
public Order updateOrderStatusByOrderId(String orderId, String status) {
    Order order = orderRepository.findByOrderId(orderId);
    if (order != null) {
        // 🚫 Prevent double cancel
        if (OrderStatus.CANCEL.getName().equals(order.getStatus())) {
            return order;
        }

        // ✅ Restore stock ONLY if cancelling
        if (OrderStatus.CANCEL.getName().equals(status)) {
            // Restore stock for all order items
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                int cancelQty = item.getQuantity();
                // 🔁 restore stock
                product.setStock(product.getStock() + cancelQty);
                productService.saveProduct(product);
            }
        }

        order.setStatus(status);
        return orderRepository.save(order);
    }
    return null;
}

@Override
public List<Order> getAllOrdersNew() {
    return orderRepository.findAllByOrderByOrderDateDesc();
}

@Override
public Page<Order> getAllOrdersPaginationNew(Integer pageNo, Integer pageSize) {
    Pageable pageable = PageRequest.of(pageNo, pageSize);
    return orderRepository.findAllByOrderByOrderDateDesc(pageable);
}

@Override
public List<OrderItem> getOrderItemsByOrder(Order order) {
    return orderItemRepository.findByOrder(order);
}

@Override
public Page<Order> getOrdersByStatusPagination(String status, Integer pageNo, Integer pageSize) {
    Pageable pageable = PageRequest.of(pageNo, pageSize);
    return orderRepository.findByStatusOrderByOrderDateDesc(status, pageable);
}

}
