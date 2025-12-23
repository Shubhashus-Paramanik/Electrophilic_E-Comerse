package com.owntech.shopping_cart.service;

import java.util.List;

import com.owntech.shopping_cart.model.Cart;

public interface CartService {
    public Cart saveCart(Long productId, Long userId);
    public List<Cart> getCartByUser(Long userId);
    public Integer getCountCart(Long userId);
    public void updateQuantity(String str, Long cartId);
    public void deleteCartItem(Long cartId);
    
    // sort the cart show
}
