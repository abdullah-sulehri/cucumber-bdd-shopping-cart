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
 * Step definitions for adding, removing, and checking items in the cart.
 */
public class CartItemSteps {

    private final CartWorld world;

    public CartItemSteps(CartWorld world) {
        this.world = world;
    }

    @Given("the shopping cart is empty")
    public void theShoppingCartIsEmpty() {
        world.cart.clear();
        world.caughtException = null;
    }

    @When("the customer adds {int} {string} to the cart")
    public void theCustomerAddsToTheCart(int quantity, String item) {
        world.cart.addItem(item, quantity);
    }

    @When("the customer attempts to add {int} {string} to the cart")
    public void theCustomerAttemptsToAddToTheCart(int quantity, String item) {
        try {
            world.cart.addItem(item, quantity);
        } catch (IllegalArgumentException ex) {
            world.caughtException = ex;
        }
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps();
        for (Map<String, String> row : rows) {
            String item = row.get("item");
            int quantity = Integer.parseInt(row.get("quantity"));
            world.cart.addItem(item, quantity);
        }
    }

    @Given("the customer adds {int} Pen, {int} Notebook, {int} Backpack, and {int} Headphones")
    public void theCustomerAddsItemQuantities(int pens, int notebooks, int backpacks, int headphones) {
        if (pens > 0) {
            world.cart.addItem("Pen", pens);
        }
        if (notebooks > 0) {
            world.cart.addItem("Notebook", notebooks);
        }
        if (backpacks > 0) {
            world.cart.addItem("Backpack", backpacks);
        }
        if (headphones > 0) {
            world.cart.addItem("Headphones", headphones);
        }
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String item) {
        world.cart.removeItem(item);
    }

    @Then("the quantity of {string} in the cart should be {int}")
    public void theQuantityOfInTheCartShouldBe(String item, int expectedQty) {
        assertEquals(expectedQty, world.cart.getItemQuantity(item));
    }

    @Then("the cart should contain {string}")
    public void theCartShouldContain(String item) {
        assertTrue(world.cart.containsItem(item));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String item) {
        assertFalse(world.cart.containsItem(item));
    }

    @Then("the action should fail with message {string}")
    public void theActionShouldFailWithMessage(String expectedMessage) {
        assertNotNull(world.caughtException, "Expected an exception to be thrown");
        assertEquals(expectedMessage, world.caughtException.getMessage());
    }

    @Then("the error outcome should be {string}")
    public void theErrorOutcomeShouldBe(String expectedError) {
        if ("none".equals(expectedError)) {
            assertNull(world.caughtException, "Expected no error");
        } else {
            assertNotNull(world.caughtException, "Expected error: " + expectedError);
            assertEquals(expectedError, world.caughtException.getMessage());
        }
    }
}
