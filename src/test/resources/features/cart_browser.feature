Feature: Shopping Cart Browser Checkout (Selenium WebDriver Bonus)
  As an online store customer using a web browser
  I want to add items and apply a discount code through the web interface
  So that my browser cart total matches the store pricing and shipping rules

  @browser @bonus @regression
  Scenario: Checkout $100 cart with SAVE20 discount through Selenium WebDriver
    Given the customer opens the shopping cart web page in a browser
    When the customer adds 1 "Headphones" using the browser cart form
    And the customer adds 1 "Backpack" using the browser cart form
    And the customer applies discount code "SAVE20" in the browser
    Then the browser page should display discounted subtotal $80.00 and total $80.00
