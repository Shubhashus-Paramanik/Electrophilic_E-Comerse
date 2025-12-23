package com.owntech.shopping_cart.service.impl;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.owntech.shopping_cart.model.Cart;
import com.owntech.shopping_cart.model.OrderAddress;
import com.owntech.shopping_cart.model.OrderRequest;
import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.ProductOrder;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.CartRepository;
import com.owntech.shopping_cart.repository.ProductOrderRepository;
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
    private ProductOrderRepository productOrderRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CommonUtil commonUtil;
    @Autowired 
    private ProductService productService;
    @Autowired
    private UserRepository userRepository;

    @Transactional
    @Override
    public void savOrder(Long userId,  OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException {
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
       
      for(Cart cart:carts){
        Product product =cart.getProduct();

        product.setStock(product.getStock() - cart.getQuantity());
        productService.saveProduct(product);
// =============================================

        ProductOrder  order=new ProductOrder();
        order.setOrderId(UUID.randomUUID().toString());
        order.setOrderDate(LocalDate.now());
        order.setProduct(cart.getProduct());
        order.setPrice(cart.getProduct().getDiscountPrice());
        order.setQuentity(cart.getQuantity());
        order.setUser(cart.getUser());
        order.setStatus(OrderStatus.IN_PROGRESS.getName());
        order.setPaymentType(orderRequest.getPaymentType());
      OrderAddress address=new OrderAddress();
      address.setFirstName(orderRequest.getFirstName());
        address.setEmail(orderRequest.getEmail());
        address.setMobileNo(orderRequest.getMobileNo());
        address.setAddress(orderRequest.getAddress());
         address.setLandmark(orderRequest.getLandmark());
        address.setCity(orderRequest.getCity());
        address.setState(orderRequest.getState());
        address.setPincode(orderRequest.getPincode());

        order.setOrderAddress(address);

       ProductOrder saveOrder= productOrderRepository.save(order);
   commonUtil.sendMailForProductOrder(saveOrder,"success");

       }  
       // 🧹 CLEAR CART AFTER SUCCESSFUL ORDER
    cartRepository.deleteByUserId(userId);
    }

//this is for the buy now feature
@Transactional
    @Override
    public void savOrderNow(Long userId, OrderRequest orderRequest)
        throws UnsupportedEncodingException, MessagingException {

          int qty = orderRequest.getQuantity();
         Product product= productService.getProductById(orderRequest.getProductId());
         
  

    if (product.getStock() < qty) {//edit 
                throw new RuntimeException("Out of stock");    
}


     // reduce stock
    product.setStock(product.getStock() - qty);
    productService.saveProduct(product);
          
            ProductOrder  order=new ProductOrder();
        order.setOrderId(UUID.randomUUID().toString());
        order.setOrderDate(LocalDate.now());
        order.setProduct(product);
        order.setPrice(product.getDiscountPrice());
        order.setQuentity(qty);

        Optional<UserDtls> user=userRepository.findById(userId);
        order.setUser(user.get());
        order.setStatus(OrderStatus.IN_PROGRESS.getName());
        order.setPaymentType(orderRequest.getPaymentType());
        
      OrderAddress address=new OrderAddress();
      address.setFirstName(orderRequest.getFirstName());
        address.setEmail(orderRequest.getEmail());
        address.setMobileNo(orderRequest.getMobileNo());
        address.setAddress(orderRequest.getAddress());
         address.setLandmark(orderRequest.getLandmark());
        address.setCity(orderRequest.getCity());
        address.setState(orderRequest.getState());
        address.setPincode(orderRequest.getPincode());

        order.setOrderAddress(address);

       ProductOrder saveOrder= productOrderRepository.save(order);
   commonUtil.sendMailForProductOrder(saveOrder,"success");
   
    }

    @Override
    public List<ProductOrder> getOrderByUser(Long userId) {
   List<ProductOrder> orders= productOrderRepository.findByUserId(userId);
      return orders;
    }

    @Override
    public ProductOrder updateOrderStatus(Long id, String status) {
     Optional<ProductOrder> findById=productOrderRepository.findById(id);
     if(findById.isPresent()){
     ProductOrder productOrder = findById.get();
     productOrder.setStatus(status);
     ProductOrder updateOrder= productOrderRepository.save(productOrder);
     return updateOrder;
     }
     return null;
    }

    @Override
    public List<ProductOrder> getAllOrders() {
    return productOrderRepository.findAll();
    }


     @Override
    public Page<ProductOrder> getAllOrdersPagination(Integer pageNo,Integer pageSize) {
      Pageable pageable=PageRequest.of(pageNo,pageSize);
      return productOrderRepository.findAll(pageable);
     
    }

    @Override
    public ProductOrder getOrderByOrderId(String orderId) {
     ProductOrder findByOrderId = productOrderRepository.findByOrderId(orderId);
      return findByOrderId;
         
    }

    @Override
    public List<ProductOrder> getOrdersByStatus(String status) {
       return productOrderRepository.findByStatusContainingIgnoreCase(status);
    }
    // findByProductId
    @Override
public List<ProductOrder> getOrdersByProductId(Long productId) {
    return productOrderRepository.findByProduct_Id(productId);
}


    

   
    

    
}
