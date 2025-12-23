package com.owntech.shopping_cart.event;

import java.util.List;

import com.owntech.shopping_cart.model.ProductOrder;
import com.owntech.shopping_cart.model.UserDtls;


public class CartOrderPlacedEvent {

     private final UserDtls user;
    private final List<ProductOrder> orders;

    public CartOrderPlacedEvent(UserDtls user, List<ProductOrder> orders) {
        this.user = user;
        this.orders = orders;
    }

    public UserDtls getUser() {
        return user;
    }

    public List<ProductOrder> getOrders() {
        return orders;
    }
}
