package shop.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import shop.support.CartWebServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Selenium WebDriver steps for running a shopping cart scenario through a browser (Bonus Task).
 */
public class BrowserCartSteps {

    private CartWebServer webServer;
    private WebDriver driver;

    @Before("@browser")
    public void startBrowserAndServer() throws IOException {
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);
        webServer = new CartWebServer();
        webServer.start();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-gpu", "--window-size=1280,800");
        driver = new ChromeDriver(options);
    }

    @After("@browser")
    public void stopBrowserAndServer() {
        if (driver != null) {
            driver.quit();
        }
        if (webServer != null) {
            webServer.stop();
        }
    }

    @Given("the customer opens the shopping cart web page in a browser")
    public void theCustomerOpensTheShoppingCartWebPageInABrowser() {
        driver.get(webServer.getBaseUrl());
    }

    @When("the customer adds {int} {string} using the browser cart form")
    public void theCustomerAddsUsingTheBrowserCartForm(int quantity, String item) {
        Select itemDropdown = new Select(driver.findElement(By.id("item-select")));
        itemDropdown.selectByValue(item);

        WebElement qtyInput = driver.findElement(By.id("qty-input"));
        qtyInput.clear();
        qtyInput.sendKeys(String.valueOf(quantity));

        WebElement addBtn = driver.findElement(By.id("add-btn"));
        addBtn.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(addBtn));
    }

    @When("the customer applies discount code {string} in the browser")
    public void theCustomerAppliesDiscountCodeInTheBrowser(String code) {
        WebElement codeInput = driver.findElement(By.id("discount-input"));
        codeInput.clear();
        codeInput.sendKeys(code);

        WebElement applyBtn = driver.findElement(By.id("apply-discount-btn"));
        applyBtn.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(applyBtn));
    }

    @Then("the browser page should display discounted subtotal {money} and total {money}")
    public void theBrowserPageShouldDisplayDiscountedSubtotalAndTotal(BigDecimal expectedDiscounted, BigDecimal expectedTotal) {
        String actualDiscountedText = driver.findElement(By.id("discounted-subtotal")).getText();
        String actualTotalText = driver.findElement(By.id("total")).getText();

        assertEquals("$" + expectedDiscounted.toPlainString(), actualDiscountedText);
        assertEquals("$" + expectedTotal.toPlainString(), actualTotalText);
    }
}
