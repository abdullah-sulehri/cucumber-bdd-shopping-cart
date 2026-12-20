package shop.support;

import shop.Cart;

/**
 * Shared state object (Task 2G).
 * PicoContainer creates one fresh CartWorld per scenario and injects it
 * into CartHooks, CartItemSteps, and CartPricingSteps.
 */
public class CartWorld {

    public Cart cart = new Cart();
    public Exception caughtException = null;

    public void reset() {
        this.cart = new Cart();
        this.caughtException = null;
    }

    public void cleanup() {
        if (this.cart != null) {
            this.cart.clear();
        }
        this.caughtException = null;
    }
}
