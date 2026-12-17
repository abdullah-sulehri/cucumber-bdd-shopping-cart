package shop.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.support.CartWorld;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Step definitions for adding, removing, and validating items in shop.Cart.
 * Receives shared CartWorld via cucumber-picocontainer constructor injection.
 */
public class CartItemSteps {

    private final CartWorld world;

    public CartItemSteps(CartWorld world) {
        this.world = world;
    }

    @Given("the shopping cart is empty")
    public void theShoppingCartIsEmpty() {
        world.getCart().clear();
        world.clearException();
    }

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int quantity, String item) {
        world.getCart().addItem(item, quantity);
    }

    @When("the customer attempts to add {int} {string} to the cart")
    public void theCustomerAttemptsToAddToTheCart(int quantity, String item) {
        try {
            world.getCart().addItem(item, quantity);
        } catch (IllegalArgumentException ex) {
            world.setCaughtException(ex);
        }
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String item = row.get("item").trim();
            int quantity = Integer.parseInt(row.get("quantity").trim());
            world.getCart().addItem(item, quantity);
        }
    }

    @Given("the customer adds items from selection {string}")
    public void theCustomerAddsItemsFromSelection(String selection) {
        if (selection == null || selection.isBlank()) {
            return;
        }
        String[] entries = selection.split(",");
        for (String entry : entries) {
            String[] parts = entry.trim().split("\\s+", 2);
            int quantity = Integer.parseInt(parts[0].trim());
            String item = parts[1].trim();
            world.getCart().addItem(item, quantity);
        }
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String item) {
        world.getCart().removeItem(item);
    }

    @Then("the quantity of {string} in the cart should be {int}")
    public void theQuantityOfInTheCartShouldBe(String item, int expectedQty) {
        assertEquals(expectedQty, world.getCart().getItemQuantity(item));
    }

    @Then("the cart should contain {string}")
    public void theCartShouldContain(String item) {
        assertTrue(world.getCart().containsItem(item));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(world.getCart().containsItem(item));
    }

    @Then("the action should fail with message {string}")
    public void theActionShouldFailWithMessage(String expectedMessage) {
        assertNotNull(world.getCaughtException(), "Expected an exception to be thrown");
        assertEquals(expectedMessage, world.getCaughtException().getMessage());
    }

    @Then("the error outcome should be {string}")
    public void theErrorOutcomeShouldBe(String expectedError) {
        if (expectedError == null || expectedError.isEmpty() || "none".equalsIgnoreCase(expectedError)) {
            assertNull(world.getCaughtException(), "Expected no exception to be thrown");
        } else {
            assertNotNull(world.getCaughtException(), "Expected an exception with message: " + expectedError);
            assertEquals(expectedError, world.getCaughtException().getMessage());
        }
    }
}
