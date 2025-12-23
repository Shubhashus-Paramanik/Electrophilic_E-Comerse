package com.owntech.shopping_cart.event;


import com.owntech.shopping_cart.model.ProductOrder;


public class BuyNowOrderPlacedEvent {

    private final ProductOrder order;

    public BuyNowOrderPlacedEvent(ProductOrder order) {
        this.order = order;
    }

    public ProductOrder getOrder() {
        return order;
    }
}
