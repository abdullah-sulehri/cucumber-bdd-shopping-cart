package shop.hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import shop.support.CartWorld;

import java.nio.charset.StandardCharsets;

/**
 * Cucumber lifecycle hooks for setup, failure diagnostics, and teardown (Task 2D).
 */
public class CartHooks {

    private final CartWorld world;

    public CartHooks(CartWorld world) {
        this.world = world;
    }

    @Before
    public void setUpCart() {
        world.reset();
    }

    @AfterStep
    public void afterEachStep(Scenario scenario) {
        if (scenario.isFailed()) {
            String diagnostic = String.format(
                    "Step failed in scenario '%s'. Cart items: %s, Last error: %s",
                    scenario.getName(),
                    world.getCart().getItems(),
                    world.getCaughtException() != null ? world.getCaughtException().getMessage() : "none"
            );
            System.err.println("[CartHooks] " + diagnostic);
            scenario.log(diagnostic);
            scenario.attach(diagnostic.getBytes(StandardCharsets.UTF_8), "text/plain", "Failure Diagnostics");
        }
    }

    @After
    public void cleanUpCart() {
        world.cleanup();
    }
}
