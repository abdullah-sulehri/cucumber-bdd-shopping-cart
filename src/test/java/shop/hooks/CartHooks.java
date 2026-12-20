package shop.hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.support.CartWorld;

/**
 * Cucumber lifecycle hooks (Task 2D).
 */
public class CartHooks {

    private final CartWorld world;

    public CartHooks(CartWorld world) {
        this.world = world;
    }

    @Before
    public void beforeScenario() {
        world.reset();
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        if (scenario.isFailed()) {
            String message = "Step failed in scenario: " + scenario.getName()
                    + " | Cart items: " + world.cart.getItems();
            System.out.println(message);
            scenario.log(message);
        }
    }

    @After
    public void afterScenario() {
        world.cleanup();
    }
}
