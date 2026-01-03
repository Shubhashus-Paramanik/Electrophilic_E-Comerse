package com.owntech.shopping_cart.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.owntech.shopping_cart.model.Cart;
import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.CartRepository;
import com.owntech.shopping_cart.repository.ProductRepository;
import com.owntech.shopping_cart.repository.UserRepository;
import com.owntech.shopping_cart.service.CartService;

@Service
public class CartServiceImpl implements CartService {

  @Autowired
  private CartRepository cartRepository;
  @Autowired
  private ProductRepository productRepository;
  @Autowired
  private UserRepository userRepository;

  @Override
  public Cart saveCart(Long productId, Long userId) {
    // UserDtls user = userRepository.findById(userId).get();
    // Product product = productRepository.findById(productId).get();
    UserDtls user = userRepository.findById(userId).orElse(null);
    Product product = productRepository.findById(productId).orElse(null);
    if (ObjectUtils.isEmpty(user) || ObjectUtils.isEmpty(product)) {
      return null;
    }
    Cart cartStatus = cartRepository.findByProductIdAndUserId(productId, userId);
    Cart cart = null;
    if (ObjectUtils.isEmpty(cartStatus)) {
      cart = new Cart();
      cart.setProduct(product);
      cart.setUser(user);
      cart.setQuantity(1);
      cart.setTotalPrice(1 * product.getDiscountPrice());
    } else {
      cart = cartStatus;
      cart.setQuantity(cart.getQuantity() + 1);
      cart.setTotalPrice(cart.getQuantity() * cart.getProduct().getDiscountPrice());

    }
    Cart saveCart = cartRepository.save(cart);

    return saveCart;

  }

  @Override
  public List<Cart> getCartByUser(Long userId) {
    List<Cart> carts = cartRepository.findByUserId(userId);

    Double totalOrderPrice = 0.0;

    List<Cart> updatedCarts = new ArrayList<>();
    // for (Cart c : carts) {
    //   Double totalPrice = (c.getProduct().getDiscountPrice() * c.getQuantity());
    //   c.setTotalPrice(totalPrice);
    //   totalOrderPrice = totalOrderPrice + totalPrice;
    //   c.setTotalOrderPrice(totalOrderPrice);
    //   updatedCarts.add(c);
    // }

    for (Cart c : carts) {

    Product product = c.getProduct();
    int stock = (int) product.getStock();

    // 🔒 Auto-fix cart quantity if stock reduced
    if (c.getQuantity() > stock) {
        c.setQuantity(stock);
        cartRepository.save(c);
    }

    // If stock is zero → remove cart item
    if (stock == 0) {
        cartRepository.delete(c);
        continue;
    }

    Double totalPrice = product.getDiscountPrice() * c.getQuantity();
    c.setTotalPrice(totalPrice);

    totalOrderPrice += totalPrice;
    c.setTotalOrderPrice(totalOrderPrice);

    updatedCarts.add(c);
}

    return updatedCarts;
  }

  @Override
  public Integer getCountCart(Long userId) {
    Integer countByUserId = cartRepository.countByUserId(userId);
    return countByUserId;
  }

  // @Override
  // public void updateQuantity(String str, Long cartId) {
  //   Cart cart = cartRepository.findById(cartId).get();
  //   int updateQuantity;
  //   if (str.equalsIgnoreCase("de")) {
  //     updateQuantity = cart.getQuantity() - 1;
  //     if (updateQuantity <= 0) {
  //       cartRepository.delete(cart);
  //     } else {
  //       cart.setQuantity(updateQuantity);
  //       cartRepository.save(cart);
  //     }
  //   } else {
  //     updateQuantity = cart.getQuantity() + 1;
  //     cart.setQuantity(updateQuantity);
  //     cartRepository.save(cart);
  //   }
  // }
  @Override
public void updateQuantity(String str, Long cartId) {

    Cart cart = cartRepository.findById(cartId).orElse(null);
    if (cart == null) return;

    Product product = cart.getProduct();
    int currentQty = cart.getQuantity();
    int stock = (int) product.getStock();

    if (str.equalsIgnoreCase("de")) {

        int newQty = currentQty - 1;

        if (newQty <= 0) {
            cartRepository.delete(cart);   // remove item
        } else {
            cart.setQuantity(newQty);
            cartRepository.save(cart);
        }

    } else { // increase

        if (currentQty < stock) {
            cart.setQuantity(currentQty + 1);
            cartRepository.save(cart);
        }
        // else do NOTHING → stock limit reached
    }
}


  @Override
  public void deleteCartItem(Long cartId) {
    cartRepository.deleteById(cartId);
    
    
  }


  // show the sort cart

}
