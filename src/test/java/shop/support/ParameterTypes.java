package shop.support;

import io.cucumber.java.ParameterType;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Custom Cucumber Parameter Types (Task 2C).
 */
public class ParameterTypes {

    @ParameterType("\\$([0-9]+(?:\\.[0-9]{1,2})?)")
    public BigDecimal money(String amount) {
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
    }
}
