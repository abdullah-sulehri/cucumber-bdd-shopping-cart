package shop.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CartSteps {

    private Cart cart;
    private Exception caughtException;

    @Given("the shopping cart is empty")
    public void theShoppingCartIsEmpty() {
        this.cart = new Cart();
        this.caughtException = null;
    }

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int quantity, String item) {
        cart.addItem(item, quantity);
    }

    @When("the customer attempts to add {int} {string} to the cart")
    public void theCustomerAttemptsToAddToTheCart(int quantity, String item) {
        try {
            cart.addItem(item, quantity);
        } catch (IllegalArgumentException ex) {
            this.caughtException = ex;
        }
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String item) {
        cart.removeItem(item);
    }

    @Then("the quantity of {string} in the cart should be {int}")
    public void theQuantityOfInTheCartShouldBe(String item, int expectedQty) {
        assertEquals(expectedQty, cart.getItemQuantity(item));
    }

    @Then("the cart should contain {string}")
    public void theCartShouldContain(String item) {
        assertTrue(cart.containsItem(item));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(cart.containsItem(item));
    }

    @Then("the cart subtotal should be ${double}")
    public void theCartSubtotalShouldBe(double expectedSubtotal) {
        assertEquals(expectedSubtotal, cart.getSubtotal(), 0.001);
    }

    @Then("the shipping fee should be ${double}")
    public void theShippingFeeShouldBe(double expectedShipping) {
        assertEquals(expectedShipping, cart.getShipping(), 0.001);
    }

    @Then("the total amount should be ${double}")
    public void theTotalAmountShouldBe(double expectedTotal) {
        assertEquals(expectedTotal, cart.getTotal(), 0.001);
    }

    @Then("the action should fail with message {string}")
    public void theActionShouldFailWithMessage(String expectedMessage) {
        assertNotNull(caughtException, "Expected an exception to be thrown");
        assertEquals(expectedMessage, caughtException.getMessage());
    }
}
