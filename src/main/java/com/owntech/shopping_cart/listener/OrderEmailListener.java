package com.owntech.shopping_cart.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.owntech.shopping_cart.event.BuyNowOrderPlacedEvent;
import com.owntech.shopping_cart.event.CartOrderPlacedEvent;
import com.owntech.shopping_cart.util.CommonUtil;

@Component
public class OrderEmailListener {
    @Autowired
    private CommonUtil commonUtil;

    // ✅ Buy Now → Single product → Single mail
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleBuyNowOrder(BuyNowOrderPlacedEvent event) {

        try {
            commonUtil.sendMailForProductOrder(
                event.getOrder(),
                "Success"
            );
        } catch (Exception e) {
            // log only, NEVER break app
            e.printStackTrace();
        }
    }

    // ✅ Cart Order → Multiple products → ONE combined mail
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCartOrder(CartOrderPlacedEvent event) {

        try {
            commonUtil.sendCombinedOrderMail(
                event.getUser(),
                event.getOrders()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
