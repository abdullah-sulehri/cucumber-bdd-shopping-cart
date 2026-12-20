package shop.support;

import io.cucumber.java.ParameterType;

/**
 * Custom Parameter Type (Task 2C).
 * Converts money strings like "$40.00" in Gherkin directly into a Java double.
 */
public class ParameterTypes {

    @ParameterType("\\$([0-9]+\\.?[0-9]*)")
    public double money(String amount) {
        return Double.parseDouble(amount);
    }
}
