Feature: Shopping Cart Management
  As an online store customer
  I want to add and remove catalogue items, apply valid discount codes, and receive accurate shipping charges
  So that my shopping cart totals and checkout validations always follow store policy

  Background:
    Given the shopping cart is empty

  Rule: Customers can add, accumulate, and remove catalogue items

    @smoke @regression
    Scenario: Add one item to the cart
      When the customer adds 1 "Backpack" to the cart
      Then the quantity of "Backpack" in the cart should be 1
      And the cart subtotal should be $40.00

    @regression
    Scenario: Add the same item twice increases its quantity
      When the customer adds 2 "Pen" to the cart
      And the customer adds 3 "Pen" to the cart
      Then the quantity of "Pen" in the cart should be 5
      And the cart subtotal should be $10.00

    @smoke @regression
    Scenario: Remove an item from the cart
      Given the customer adds 2 "Pen" to the cart
      And the customer adds 1 "Notebook" to the cart
      When the customer removes "Pen" from the cart
      Then the cart should contain "Notebook"
      And the cart subtotal should be $5.00
      But the cart should not contain "Pen"

    @regression
    Scenario: Calculate subtotal of mixed items added via DataTable
      When the customer adds these items:
        | item       | quantity |
        | Pen        | 2        |
        | Notebook   | 3        |
        | Backpack   | 1        |
        | Headphones | 1        |
      Then the cart subtotal should be $119.00
      And the shipping fee should be $0.00

  Rule: Cart calculates empty totals, discount codes, and shipping boundaries accurately

    @smoke @regression
    Scenario: Empty cart total is zero
      Then the cart subtotal should be $0.00
      And the shipping fee should be $0.00
      And the total amount should be $0.00

    @regression
    Scenario: Shipping fee of $5 is charged when discounted subtotal is under $50
      When the customer adds 1 "Backpack" to the cart
      And the customer adds 1 "Notebook" to the cart
      Then the cart subtotal should be $45.00
      And the shipping fee should be $5.00
      And the total amount should be $50.00

    @smoke @regression
    Scenario: Shipping is free when discounted subtotal is $50 or more
      When the customer adds 1 "Headphones" to the cart
      Then the cart subtotal should be $60.00
      And the shipping fee should be $0.00
      And the total amount should be $60.00

    @regression
    Scenario Outline: Discount codes and $50 shipping threshold calculations
      Given the customer adds <pens> Pen, <notebooks> Notebook, <backpacks> Backpack, and <headphones> Headphones
      When the customer applies discount code "<code>"
      Then the applied discount rate should be <rate>%
      And the discounted subtotal should be <discounted>
      And the shipping fee should be <shipping>
      And the total amount should be <total>
      And the error outcome should be "<error>"

      Examples:
        | pens | notebooks | backpacks | headphones | code      | rate | discounted | shipping | total  | error        |
        | 2    | 1         | 1         | 0          | NONE      | 0.0  | $49.00     | $5.00    | $54.00 | none         |
        | 0    | 2         | 1         | 0          | NONE      | 0.0  | $50.00     | $0.00    | $50.00 | none         |
        | 0    | 2         | 1         | 0          | SAVE10    | 10.0 | $45.00     | $5.00    | $50.00 | none         |
        | 0    | 0         | 0         | 1          | SAVE10    | 10.0 | $54.00     | $0.00    | $54.00 | none         |
        | 2    | 7         | 0         | 1          | SAVE20    | 0.0  | $99.00     | $0.00    | $99.00 | none         |
        | 0    | 0         | 1         | 1          | SAVE20    | 20.0 | $80.00     | $0.00    | $80.00 | none         |
        | 0    | 0         | 1         | 0          | INVALID50 | 0.0  | $40.00     | $5.00    | $45.00 | Invalid code |

  Rule: Cart refuses invalid actions and keeps removed items absent

    @negative
    Scenario: Refuse adding an item with quantity zero
      When the customer attempts to add 0 "Pen" to the cart
      Then the action should fail with message "Quantity must be at least 1"
      And the quantity of "Pen" in the cart should be 0

    @negative
    Scenario: Refuse adding an eleventh unit of the same item
      Given the customer adds 10 "Pen" to the cart
      When the customer attempts to add 1 "Pen" to the cart
      Then the action should fail with message "Maximum 10 of any one item allowed"
      And the quantity of "Pen" in the cart should be 10

    @negative
    Scenario: Refuse applying an unrecognized discount code
      Given the customer adds 1 "Backpack" to the cart
      When the customer applies discount code "WELCOME99"
      Then the action should fail with message "Invalid code"
      And the discounted subtotal should be $40.00

    @negative
    Scenario: Removed item must not appear in the cart
      Given the customer adds 1 "Headphones" to the cart
      And the customer adds 2 "Notebook" to the cart
      When the customer removes "Headphones" from the cart
      Then the cart should not contain "Headphones"
      And the quantity of "Headphones" in the cart should be 0
      And the cart should contain "Notebook"
