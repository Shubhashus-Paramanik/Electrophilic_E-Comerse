package com.owntech.shopping_cart.event;

import java.util.List;

import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.UserDtls;


public class CartOrderPlacedEvent {

     private final UserDtls user;
    private final List<Order> orders;

    public CartOrderPlacedEvent(UserDtls user, List<Order> orders) {
        this.user = user;
        this.orders = orders;
    }

    public UserDtls getUser() {
        return user;
    }

    public List<Order> getOrders() {
        return orders;
    }
}
