package shop;

import java.util.HashMap;
import java.util.Map;

/**
 * Shopping Cart System Under Test (SUT).
 * All business rules live in this class, completely separate from Cucumber step classes.
 */
public class Cart {

    private final Map<String, Double> catalogue = new HashMap<>();
    private final Map<String, Integer> items = new HashMap<>();
    private String discountCode = null;

    public Cart() {
        catalogue.put("Pen", 2.0);
        catalogue.put("Notebook", 5.0);
        catalogue.put("Backpack", 40.0);
        catalogue.put("Headphones", 60.0);
    }

    public void addItem(String itemName, int quantity) {
        if (!catalogue.containsKey(itemName)) {
            throw new IllegalArgumentException("Unknown item: " + itemName);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        int currentQty = items.getOrDefault(itemName, 0);
        int newQty = currentQty + quantity;
        if (newQty > 10) {
            throw new IllegalArgumentException("Maximum 10 of any one item allowed");
        }

        items.put(itemName, newQty);
    }

    public void removeItem(String itemName) {
        items.remove(itemName);
    }

    public boolean containsItem(String itemName) {
        return items.containsKey(itemName);
    }

    public int getItemQuantity(String itemName) {
        return items.getOrDefault(itemName, 0);
    }

    public Map<String, Integer> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
        discountCode = null;
    }

    public void applyDiscountCode(String code) {
        if ("SAVE10".equals(code) || "SAVE20".equals(code)) {
            this.discountCode = code;
        } else {
            throw new IllegalArgumentException("Invalid code");
        }
    }

    public double getSubtotal() {
        double sum = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            double price = catalogue.get(entry.getKey());
            int qty = entry.getValue();
            sum += price * qty;
        }
        return roundToTwoDecimals(sum);
    }

    public double getDiscountPercentage() {
        if ("SAVE10".equals(discountCode)) {
            return 10.0;
        }
        if ("SAVE20".equals(discountCode) && getSubtotal() >= 100.0) {
            return 20.0;
        }
        return 0.0;
    }

    public double getDiscountedSubtotal() {
        double subtotal = getSubtotal();
        double discountRate = getDiscountPercentage() / 100.0;
        double discounted = subtotal - (subtotal * discountRate);
        return roundToTwoDecimals(discounted);
    }

    public double getShipping() {
        if (isEmpty()) {
            return 0.0;
        }
        if (getDiscountedSubtotal() >= 50.0) {
            return 0.0;
        }
        return 5.0;
    }

    public double getTotal() {
        return roundToTwoDecimals(getDiscountedSubtotal() + getShipping());
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
