package shop.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.support.CartWorld;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Step definitions for discounts, shipping boundaries, and money assertions.
 * Uses both Custom @ParameterType {money} (Task 2C) and {double} / {string}.
 */
public class CartPricingSteps {

    private final CartWorld world;

    public CartPricingSteps(CartWorld world) {
        this.world = world;
    }

    @When("the customer applies discount code {string}")
    public void theCustomerAppliesDiscountCode(String code) {
        if ("NONE".equalsIgnoreCase(code) || code.isBlank()) {
            return;
        }
        try {
            world.getCart().applyDiscountCode(code);
        } catch (IllegalArgumentException ex) {
            world.setCaughtException(ex);
        }
    }

    @Then("the cart subtotal should be {money}")
    public void theCartSubtotalShouldBe(BigDecimal expectedSubtotal) {
        assertEquals(expectedSubtotal, world.getCart().getSubtotalDecimal());
    }

    @Then("the discounted subtotal should be {money}")
    public void theDiscountedSubtotalShouldBe(BigDecimal expectedDiscountedSubtotal) {
        assertEquals(expectedDiscountedSubtotal, world.getCart().getDiscountedSubtotalDecimal());
    }

    @Then("the shipping fee should be {money}")
    public void theShippingFeeShouldBe(BigDecimal expectedShipping) {
        assertEquals(expectedShipping, world.getCart().getShippingDecimal());
    }

    @Then("the total amount should be {money}")
    public void theTotalAmountShouldBe(BigDecimal expectedTotal) {
        assertEquals(expectedTotal, world.getCart().getTotalDecimal());
    }

    @Then("the applied discount rate should be {double}%")
    public void theAppliedDiscountRateShouldBe(double expectedRate) {
        assertEquals(expectedRate, world.getCart().getDiscountPercentage(), 0.001);
    }
}
