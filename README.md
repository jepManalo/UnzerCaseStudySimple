# Project Overview

This project contains an automated UI test for the Tillhub Shop using **Playwright with Java**.

The test validates the cart functionality by:

- Searching for a product
- Verifying search results
- Adding multiple products from different categories
- Verifying product details page
- Verifying cart details page
- Validating cart totals including tax

The implementation intentionally avoids unnecessary abstraction (e.g., Page Object Model (POM) and cucumber BDD) to keep the solution **concise and easy to review** for a single end-to-end test.

# Tech Stack
- Java 21
- Playwright for Java
- Maven
- JUnit 5
- Allure Reporting

# Design Decisions

- The automation code focuses on **clarity and conciseness** rather than heavy abstraction.
- A Page Object Model (POM) and cucumber BDD was intentionally **not introduced** since the assignment contains a single test flow and limited page interactions.
- Expected cart totals are validated using the **values provided in the assignment**.

# Test Case
## Title: 
Verify cart details and totals for multiple products in Tillhub Shop

## Preconditions:
1. Merchant has access to the Tillhub Shop
2. Shop is available and products are searchable
3. Cart is empty before the test starts

## Test Data:
Search term: 
Rollen

Products to add:
1. Belegrollen | Category: Shop | Quantity: 5
2. Schulung der Tillhub Kasse | Category: Services | Quantity: 1
3. Lenovo Tab M | Category: Hardware | Quantity: 1

Expected totals:
1. Subtotal excl. tax: 472,50 €
2. Tax: 89,78 €
3. Total incl. tax: 562,28 €

## Test Steps
1. Open the Tillhub Shop https://portal.tillhub.com/shop.
2. Search for Rollen.
3. Verify that the results list contains Belegrollen POS Go & Unzer.
4. Add Belegrollen with quantity 5 to the cart.
5. Verify the product details shows correct product name and unit price.
6. Add Schulung der Tillhub Kasse from category Services with quantity 1 to the cart.
7. Verify the product details shows correct product name and unit price.
8. Add Lenovo Tab M from category Hardware with quantity 1 to the cart.
9. Verify the product details shows correct product name and unit price.
10. Navigate to the cart.
11. Verify the cart shows the correct product name, unit price, and quantity for each added item.
12. Verify the subtotal excl. tax is 472,50 €.
13. Verify the tax is 89,78 €.
14. Verify the total incl. tax is 562,28 €.

## Expected Result
1. Search results include Belegrollen POS Go & Unzer
2. All three products are added successfully to the cart
3. Correct product name and unit price are displayed in products details page
4. Each cart line displays the correct product name, unit price, and quantity
5. Cart totals match:
Subtotal excl. tax: 472,50 €
Tax: 89,78 €
Total incl. tax: 562,28 €

# How to Run the Test
## 1. Install prerequisites
Ensure the following are installed on your machine:

- Java 21
- Maven 3.8 or higher
*NOTE*: Playwright dependencies and required browser binaries are automatically downloaded during the first test run via Maven.

## 2. Install project dependencies
mvn clean install

## 3. Execute the test
mvn clean test

## 4. Open Allure report
Once the test run completes, start the Allure report server:
- mvn io.qameta.allure:allure-maven:serve

### Important:
Do not open the Allure report by directly opening: target/site/allure-maven-plugin/index.html
Always use: mvn io.qameta.allure:allure-maven:serve 
Because Allure needs a local HTTP server to load report data correctly.

## 5. Screenshot Upon Failure
If a test fails, a screenshot is captured automatically and attached to the Allure report for easier debugging.

