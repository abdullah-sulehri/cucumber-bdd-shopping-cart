package shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shopping Cart System Under Test (SUT).
 *
 * Rules:
 * - Catalogue: Pen $2, Notebook $5, Backpack $40, Headphones $60. Max 10 of any one item.
 * - Adding items: Quantity >= 1 ("Quantity must be at least 1"). Existing item increases quantity.
 *   Exceeding 10 units of any single item throws an error.
 * - Discount codes: SAVE10 -> 10% off any subtotal. SAVE20 -> 20% off when subtotal >= $100.
 *   Any other code throws "Invalid code".
 * - Shipping: $0 for empty cart, free ($0) when discounted subtotal >= $50, otherwise $5.
 */
public class Cart {

    public static final int MAX_ITEM_QUANTITY = 10;
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50.00");
    public static final BigDecimal STANDARD_SHIPPING_FEE = new BigDecimal("5.00");
    public static final BigDecimal SAVE20_MIN_SUBTOTAL = new BigDecimal("100.00");

    private static final Map<String, BigDecimal> CATALOGUE = Map.of(
            "Pen", new BigDecimal("2.00"),
            "Notebook", new BigDecimal("5.00"),
            "Backpack", new BigDecimal("40.00"),
            "Headphones", new BigDecimal("60.00")
    );

    private final Map<String, Integer> items = new LinkedHashMap<>();
    private String appliedDiscountCode = null;

    public static Map<String, BigDecimal> getCatalogue() {
        return CATALOGUE;
    }

    public void addItem(String itemName, int quantity) {
        if (itemName == null || !CATALOGUE.containsKey(itemName)) {
            throw new IllegalArgumentException("Unknown item: " + itemName);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        int existingQuantity = items.getOrDefault(itemName, 0);
        if (existingQuantity + quantity > MAX_ITEM_QUANTITY) {
            throw new IllegalArgumentException("Maximum 10 of any one item allowed");
        }
        items.put(itemName, existingQuantity + quantity);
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
        return Collections.unmodifiableMap(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
        appliedDiscountCode = null;
    }

    public void applyDiscountCode(String code) {
        if ("SAVE10".equals(code) || "SAVE20".equals(code)) {
            this.appliedDiscountCode = code;
            return;
        }
        throw new IllegalArgumentException("Invalid code");
    }

    public String getAppliedDiscountCode() {
        return appliedDiscountCode;
    }

    public BigDecimal getSubtotalDecimal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            BigDecimal price = CATALOGUE.get(entry.getKey());
            sum = sum.add(price.multiply(BigDecimal.valueOf(entry.getValue())));
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    public double getSubtotal() {
        return getSubtotalDecimal().doubleValue();
    }

    public double getDiscountPercentage() {
        if ("SAVE10".equals(appliedDiscountCode)) {
            return 10.0;
        }
        if ("SAVE20".equals(appliedDiscountCode)
                && getSubtotalDecimal().compareTo(SAVE20_MIN_SUBTOTAL) >= 0) {
            return 20.0;
        }
        return 0.0;
    }

    public BigDecimal getDiscountedSubtotalDecimal() {
        BigDecimal subtotal = getSubtotalDecimal();
        double discountPct = getDiscountPercentage();
        if (discountPct <= 0.0) {
            return subtotal;
        }
        BigDecimal multiplier = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(discountPct).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)
        );
        return subtotal.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    public double getDiscountedSubtotal() {
        return getDiscountedSubtotalDecimal().doubleValue();
    }

    public BigDecimal getShippingDecimal() {
        if (isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (getDiscountedSubtotalDecimal().compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return STANDARD_SHIPPING_FEE;
    }

    public double getShipping() {
        return getShippingDecimal().doubleValue();
    }

    public BigDecimal getTotalDecimal() {
        return getDiscountedSubtotalDecimal().add(getShippingDecimal()).setScale(2, RoundingMode.HALF_UP);
    }

    public double getTotal() {
        return getTotalDecimal().doubleValue();
    }
}
