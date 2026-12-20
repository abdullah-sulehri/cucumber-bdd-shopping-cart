package shop.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.support.CartWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Step definitions for discount codes, shipping, and price totals.
 * Uses custom @ParameterType {money} (Task 2C) as well as {double} and {string}.
 */
public class CartPricingSteps {

    private final CartWorld world;

    public CartPricingSteps(CartWorld world) {
        this.world = world;
    }

    @When("the customer applies discount code {string}")
    public void theCustomerAppliesDiscountCode(String code) {
        if ("NONE".equals(code)) {
            return;
        }
        try {
            world.cart.applyDiscountCode(code);
        } catch (IllegalArgumentException ex) {
            world.caughtException = ex;
        }
    }

    @Then("the cart subtotal should be {money}")
    public void theCartSubtotalShouldBe(double expectedSubtotal) {
        assertEquals(expectedSubtotal, world.cart.getSubtotal(), 0.01);
    }

    @Then("the discounted subtotal should be {money}")
    public void theDiscountedSubtotalShouldBe(double expectedDiscounted) {
        assertEquals(expectedDiscounted, world.cart.getDiscountedSubtotal(), 0.01);
    }

    @Then("the shipping fee should be {money}")
    public void theShippingFeeShouldBe(double expectedShipping) {
        assertEquals(expectedShipping, world.cart.getShipping(), 0.01);
    }

    @Then("the total amount should be {money}")
    public void theTotalAmountShouldBe(double expectedTotal) {
        assertEquals(expectedTotal, world.cart.getTotal(), 0.01);
    }

    @Then("the applied discount rate should be {double}%")
    public void theAppliedDiscountRateShouldBe(double expectedRate) {
        assertEquals(expectedRate, world.cart.getDiscountPercentage(), 0.01);
    }
}
