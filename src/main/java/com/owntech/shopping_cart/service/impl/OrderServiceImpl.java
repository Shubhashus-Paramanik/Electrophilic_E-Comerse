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
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public void saveOrder(Long userId,  OrderRequest orderRequest) throws UnsupportedEncodingException, MessagingException {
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
        List<ProductOrder> savedOrders = new ArrayList<>();

        // save orders

        // group id for cart order
       String groupId = UUID.randomUUID().toString();

      for(Cart cart:carts){
        Product product =cart.getProduct();

        product.setStock(product.getStock() - cart.getQuantity());
        productService.saveProduct(product);
// =============================================

        ProductOrder  order=new ProductOrder();
        order.setOrderGroupId(groupId);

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

      //  ProductOrder saveOrder= productOrderRepository.save(order);
      savedOrders.add(productOrderRepository.save(order));
  //  commonUtil.sendMailForProductOrder(saveOrder,"success");

       }  
       // 🧹 CLEAR CART AFTER SUCCESSFUL ORDER
    cartRepository.deleteByUserId(userId);
    // 4️⃣ Publish ONE event
    eventPublisher.publishEvent(
        new CartOrderPlacedEvent(carts.get(0).getUser(), savedOrders)
    );
    }

//this is for the buy now feature
@Transactional
    @Override
    public void saveOrderNow(Long userId, OrderRequest orderRequest)
        throws UnsupportedEncodingException, MessagingException {

          int qty = orderRequest.getQuantity();
         Product product= productService.getProductById(orderRequest.getProductId());
         
  

    if (product.getStock() < qty) {//edit 
                throw new RuntimeException("Out of stock");    
}

    String groupId = UUID.randomUUID().toString();

     // reduce stock
    product.setStock(product.getStock() - qty);
    productService.saveProduct(product);
          
            ProductOrder  order=new ProductOrder();

        order.setOrderGroupId(groupId); // self-grouped // self-grouped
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

       ProductOrder savedOrder= productOrderRepository.save(order);
  //  commonUtil.sendMailForProductOrder(saveOrder,"success");
  // Publish event
    eventPublisher.publishEvent(
        new BuyNowOrderPlacedEvent(savedOrder)
    );
   
    }

    

    @Override
    public List<ProductOrder> getOrderByUser(Long userId) {
   List<ProductOrder> orders= productOrderRepository.findByUserId(userId);
      return orders;
    }
    @Override
public List<ProductOrder> getOrderByUsersort(Long userId) {
    return productOrderRepository.findByUserIdOrderByOrderDateDesc(userId);
}


    // @Override
    // public ProductOrder updateOrderStatus(Long id, String status) {

    //  Optional<ProductOrder> findById=productOrderRepository.findById(id);

    //  if(findById.isPresent()){

    //    ProductOrder productOrder = findById.get();
    //    productOrder.setStatus(status);
    //    ProductOrder updateOrder= productOrderRepository.save(productOrder);
    //    return updateOrder;
    //  }
     
    //  return null;
    // }

    @Transactional
@Override
public ProductOrder updateOrderStatus(Long id, String status) {

    Optional<ProductOrder> opt = productOrderRepository.findById(id);

    if (opt.isEmpty()) {
        return null;
    }

    ProductOrder order = opt.get();

    // 🚫 Prevent double cancel
    if (OrderStatus.CANCEL.getName().equals(order.getStatus())) {
        return order;
    }

    // ✅ Restore stock ONLY if cancelling
    if (OrderStatus.CANCEL.getName().equals(status)) {

        Product product = order.getProduct();
        int cancelQty = order.getQuentity();

        // 🔁 restore stock
        product.setStock(product.getStock() + cancelQty);
        productService.saveProduct(product);
    }

    // Update order status
    order.setStatus(status);
    return productOrderRepository.save(order);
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

@Override
public Page<ProductOrder> getAllOrdersSorted(Integer pageNo, Integer pageSize) {
    Pageable pageable = PageRequest.of(pageNo, pageSize);
    return productOrderRepository.findAllByOrderByOrderDateDesc(pageable);
}

    

   
    

    
}
