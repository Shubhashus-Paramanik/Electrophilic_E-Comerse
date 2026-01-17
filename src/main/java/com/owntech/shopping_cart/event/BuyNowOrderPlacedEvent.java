package com.owntech.shopping_cart.event;


import com.owntech.shopping_cart.model.Order;


public class BuyNowOrderPlacedEvent {

    private final Order order;

    public BuyNowOrderPlacedEvent(Order order) {
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }
}
