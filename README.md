# Part A — Behaviour-Driven Development with Cucumber 7 & JUnit 5

**Course:** CSE482 — Automated Software Testing (Semester 8, Spring/Fall 2026)  
**Institution:** COMSATS University Islamabad, Lahore Campus  
**Registration No:** `SP23-BSE-103`

---

## 1. System Under Test (`shop.Cart`)

`src/main/java/shop/Cart.java` implements a self-contained shopping cart (no Spring, database, or browser) enforcing the following rules:

| Rule Area | Specification |
|---|---|
| **Catalogue** | `Pen` ($2.00), `Notebook` ($5.00), `Backpack` ($40.00), `Headphones` ($60.00). Maximum **10** units of any single item in the cart. |
| **Adding Items** | Quantity must be at least 1 (`"Quantity must be at least 1"`). Re-adding an existing item increases its quantity. Exceeding 10 units throws `"Maximum 10 of any one item allowed"`. |
| **Discount Codes** | `SAVE10` gives 10% off any subtotal. `SAVE20` gives 20% off when the subtotal is **$100.00 or more** (0% below $100). Any other code throws `"Invalid code"`. |
| **Shipping** | **$0.00** for an empty cart; **$0.00 (free)** when the discounted subtotal is **$50.00 or more**; **$5.00** otherwise. |

---

## 2. Project Structure

```text
PartA_Cucumber/
├── pom.xml
├── README.md
├── reports/
│   ├── cucumber-report.html          # Generated Cucumber HTML report (tracked in repo)
│   └── cucumber-report.json          # Generated Cucumber JSON report
├── screenshots/
│   ├── 01-undefined-steps.png        # Task 1C: Undefined-step snippets before coding
│   ├── 02-tag-run-smoke.png          # Task 2E: Running @smoke tagged scenarios
│   ├── 03-all-scenarios-passing.png  # Full test suite passing (18/18 scenarios)
│   └── 04-cucumber-html-report.png   # Cucumber HTML report view
└── src/
    ├── main/java/shop/
    │   └── Cart.java                 # Shopping Cart business logic (SUT)
    └── test/
        ├── java/shop/
        │   ├── RunCucumberTest.java          # @Suite JUnit 5 Cucumber runner
        │   ├── hooks/
        │   │   └── CartHooks.java            # @Before, @After, @AfterStep diagnostics
        │   ├── steps/
        │   │   ├── CartItemSteps.java        # Item, DataTable & error step definitions
        │   │   └── CartPricingSteps.java     # Pricing, discount & @ParameterType steps
        │   └── support/
        │       ├── CartWorld.java            # Shared state injected via PicoContainer
        │       └── ParameterTypes.java       # Custom @ParameterType {money}
        └── resources/
            ├── junit-platform.properties     # Default glue, HTML/JSON plugins, tag filter
            └── features/
                └── cart.feature              # BDD specification (Rules, Background, DataTable, Scenario Outline)
```

---

## 3. Prerequisites & Setup

- **Java:** JDK 17 or newer (`<maven.compiler.release>17</maven.compiler.release>`)
- **Build Tool:** Apache Maven 3.9+
- **Test Stack:** Cucumber `7.20.1` (`cucumber-java`, `cucumber-junit-platform-engine`, `cucumber-picocontainer`) and JUnit 5 (`junit-platform-suite`, `junit-jupiter`)

Verify your environment:

```bash
java -version
mvn -version
```

---

## 4. Running the Tests & Tag Filtering Commands

### Run All Scenarios (Default Configuration)
```bash
mvn test
```

### Run Specific Tag Groups (`-Dcucumber.filter.tags`)

Run only **`@smoke`** scenarios:
```bash
mvn test -Dcucumber.filter.tags="@smoke"
```

Run only **`@regression`** scenarios:
```bash
mvn test -Dcucumber.filter.tags="@regression"
```

Run only **`@negative`** scenarios:
```bash
mvn test -Dcucumber.filter.tags="@negative"
```

Exclude **`@negative`** scenarios:
```bash
mvn test -Dcucumber.filter.tags="not @negative"
```

---

## 5. Task Coverage Summary

- **Task 1A–1E:** Maven + JUnit 5 `@Suite` runner (`RunCucumberTest`), Gherkin feature using `Given`/`When`/`Then`/`And`/`But`, undefined-step snippets captured before implementation, reusable step definitions with `{string}`, `{int}`, and `{double}`, business logic isolated in `shop.Cart`, and 3 negative scenarios (quantity `0`, adding an `11th` unit, and verifying removed items are absent).
- **Task 2A–2G:**
  - `Background` initializing an empty cart before every scenario.
  - `Scenario Outline` with a **7-row `Examples` table** testing `SAVE10`, `SAVE20` at `$99` and `$100`, `INVALID50` (`"Invalid code"`), and the `$50` free-shipping boundary (`$49.00`, `$50.00`, `$45.00` after discount, `$54.00` after discount).
  - `DataTable` step (`When the customer adds these items:`) parsed with `dataTable.asMaps()`.
  - Custom `@ParameterType` `{money}` (`$40.00`, `$5.00`, etc.) in `ParameterTypes.java` used across four step definitions.
  - `@Before`, `@After`, and `@AfterStep` hooks in `CartHooks.java` logging failure details via `Scenario`.
  - `@smoke`, `@regression`, and `@negative` tags with defaults in `src/test/resources/junit-platform.properties`.
  - HTML (`reports/cucumber-report.html`) and JSON (`reports/cucumber-report.json`) reports generated automatically.
  - Shared `CartWorld` injected across `CartItemSteps`, `CartPricingSteps`, and `CartHooks` via `cucumber-picocontainer`, covering all three error rules (`"Quantity must be at least 1"`, `"Maximum 10 of any one item allowed"`, and `"Invalid code"`).
- **Bonus Task Implemented:** Gherkin **`Rule`** keyword grouping scenarios into three logical business policy sections inside `cart.feature`.

---

## 6. Screenshots

### 1. Undefined-Step Snippets Before Coding (Task 1C)
![Undefined Steps](screenshots/01-undefined-steps.png)

### 2. Tag-Filtered Run (`@smoke`) (Task 2E)
![Smoke Tag Run](screenshots/02-tag-run-smoke.png)

### 3. All Scenarios Passing (`mvn test`)
![All Scenarios Passing](screenshots/03-all-scenarios-passing.png)

### 4. Cucumber HTML Report (`reports/cucumber-report.html`)
![Cucumber HTML Report](screenshots/04-cucumber-html-report.png)
