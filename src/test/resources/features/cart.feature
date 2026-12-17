Feature: Shopping Cart Management
  As an online store customer
  I want to add and remove catalogue items and have my totals calculated accurately
  So that I only pay the right item prices and shipping charges at checkout

  Scenario: Add one item to the cart
    Given the shopping cart is empty
    When the customer adds 1 "Backpack" to the cart
    Then the quantity of "Backpack" in the cart should be 1
    And the cart subtotal should be $40.00

  Scenario: Add the same item twice increases its quantity
    Given the shopping cart is empty
    When the customer adds 2 "Pen" to the cart
    And the customer adds 3 "Pen" to the cart
    Then the quantity of "Pen" in the cart should be 5
    And the cart subtotal should be $10.00

  Scenario: Remove an item from the cart
    Given the shopping cart is empty
    And the customer adds 2 "Pen" to the cart
    And the customer adds 1 "Notebook" to the cart
    When the customer removes "Pen" from the cart
    Then the cart should contain "Notebook"
    And the cart subtotal should be $5.00
    But the cart should not contain "Pen"

  Scenario: Empty cart total is zero
    Given the shopping cart is empty
    Then the cart subtotal should be $0.00
    And the shipping fee should be $0.00
    And the total amount should be $0.00

  Scenario: Calculate subtotal of mixed items
    Given the shopping cart is empty
    When the customer adds 2 "Pen" to the cart
    And the customer adds 3 "Notebook" to the cart
    And the customer adds 1 "Backpack" to the cart
    Then the cart subtotal should be $59.00

  Scenario: Shipping fee of $5 is charged when discounted subtotal is under $50
    Given the shopping cart is empty
    When the customer adds 1 "Backpack" to the cart
    And the customer adds 1 "Notebook" to the cart
    Then the cart subtotal should be $45.00
    And the shipping fee should be $5.00
    And the total amount should be $50.00

  Scenario: Shipping is free when discounted subtotal is $50 or more
    Given the shopping cart is empty
    When the customer adds 1 "Headphones" to the cart
    Then the cart subtotal should be $60.00
    And the shipping fee should be $0.00
    And the total amount should be $60.00

  Scenario: Refuse adding an item with quantity zero
    Given the shopping cart is empty
    When the customer attempts to add 0 "Pen" to the cart
    Then the action should fail with message "Quantity must be at least 1"
    And the quantity of "Pen" in the cart should be 0

  Scenario: Refuse adding an eleventh unit of the same item
    Given the shopping cart is empty
    And the customer adds 10 "Pen" to the cart
    When the customer attempts to add 1 "Pen" to the cart
    Then the action should fail with message "Maximum 10 of any one item allowed"
    And the quantity of "Pen" in the cart should be 10

  Scenario: Removed item must not appear in the cart
    Given the shopping cart is empty
    And the customer adds 1 "Headphones" to the cart
    And the customer adds 2 "Notebook" to the cart
    When the customer removes "Headphones" from the cart
    Then the cart should not contain "Headphones"
    And the quantity of "Headphones" in the cart should be 0
    And the cart should contain "Notebook"
