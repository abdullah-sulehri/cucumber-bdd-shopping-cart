package shop.support;

import shop.Cart;

/**
 * Shared state container injected across step definition classes and hooks
 * via cucumber-picocontainer (Task 2G).
 */
public class CartWorld {

    private Cart cart;
    private Exception caughtException;

    public void reset() {
        this.cart = new Cart();
        this.caughtException = null;
    }

    public void cleanup() {
        if (this.cart != null) {
            this.cart.clear();
        }
        this.cart = null;
        this.caughtException = null;
    }

    public Cart getCart() {
        if (this.cart == null) {
            this.cart = new Cart();
        }
        return this.cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Exception getCaughtException() {
        return this.caughtException;
    }

    public void setCaughtException(Exception caughtException) {
        this.caughtException = caughtException;
    }

    public void clearException() {
        this.caughtException = null;
    }
}
