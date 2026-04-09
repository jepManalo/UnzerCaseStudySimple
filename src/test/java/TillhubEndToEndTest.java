import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;

import io.qameta.allure.Step;

public class TillhubEndToEndTest extends Hooks {

    @Test
    void validateCartItems() {
        page.navigate(TestData.URL);
        page.locator("[data-name='Image - Text']").waitFor();

        Locator cookieAcceptButton = page.locator("#cookiescript_accept");
        if (cookieAcceptButton.isVisible()) {
            cookieAcceptButton.click();
        }

        //---- search 'Rollen' and verify results list contains 'Belegrollen POS Go & Unzer' ---
        searchProduct(TestData.PRODUCT_SEARCH_NAME);
        verifySearchResultsContainProduct(TestData.BELEGROLLEN.name());

        //---- open 'Belegrollen' and add 5 qty to cart ---
        selectProductFromSearchResults(TestData.BELEGROLLEN_STRING);
        verifyProductName(TestData.BELEGROLLEN.name());
        verifyUnitPrice(TestData.BELEGROLLEN.unitPrice());
        updateQty(TestData.BELEGROLLEN.qty());
        addToCart();

        //---- Add Schulung der Tillhub Kasse to cart and do not update qty ---
        navigateToCategory(TestData.CATEGORY_SERVICES);
        searchAndAddProduct(TestData.SCHULUNG);

        //---- Add Lenovo Tab to cart and do not update qty ---
        navigateToCategory(TestData.CATEGORY_HARDWARE);
        searchAndAddProduct(TestData.LENOVO_TAB);

        //---- verify number of products in cart ---
        verifyCartItemCount(TestData.EXPECTED_PRODUCTS.length);

        //---- verify product details in cart ---
        for (TestData.CartItem item : TestData.EXPECTED_PRODUCTS) verifyCartProductDetails(item);

        //---- verify subtotal, tax and total price in cart ---
        verifyCartTotals(TestData.SUBTOTAL, TestData.TAX, TestData.TOTAL); 
    }

    @Step("Navigate to category: {categoryName}")
    private void navigateToCategory(String categoryName) {
        page.locator("#top_menu").getByRole(AriaRole.MENUITEM)
            .filter(new Locator.FilterOptions().setHasText(categoryName))
            .first()
            .click();
        page.getByPlaceholder("Suchen...").waitFor();
    }

    @Step("Search and add product to cart: {item}")
    private void searchAndAddProduct(TestData.CartItem item) {
        searchProduct(item.name());
        verifySearchResultsContainProduct(item.name());
        selectProductFromSearchResults(item.name());
        updateQty(item.qty());
        verifyProductName(item.name());
        verifyUnitPrice(item.unitPrice());
        addToCart();
    }

    @Step("Search product: {productName}")
    private void searchProduct(String productName) {
        Locator searchInput = page.getByPlaceholder("Suchen...");
        searchInput.click();
        searchInput.clear();
        searchInput.fill(productName);
    }

    @Step("Verify search results contain product: {expectedProduct}")
    private void verifySearchResultsContainProduct(String expectedProduct) {
        Locator searchItemsBox = page.locator(".dropdown-menu.show");
        searchItemsBox.first().waitFor();

        Locator searchedItem = searchItemsBox.locator(".dropdown-item").filter(
            new Locator.FilterOptions().setHasText(expectedProduct));

        Assertions.assertTrue(
            searchedItem.count() > 0, 
            String.format(
                "Expected product name '%s' not found in search results.",
                expectedProduct
            )
        );
    }

    @Step("Select product from search results: {productName}")
    private void selectProductFromSearchResults(String productName) {
        Locator searchItemsBox = page.locator(".dropdown-menu.show");
        searchItemsBox.first().waitFor();

        searchItemsBox.locator(".dropdown-item").filter(
            new Locator.FilterOptions().setHasText(productName)).click();
        
        page.locator("#product_detail").waitFor();
        ElementHandle productImage = page.locator("#product_detail #o-carousel-product img").elementHandle();
        page.waitForFunction("img => img.complete && img.naturalWidth > 0", productImage);
    }

    @Step("Update product quantity to: {quantity}")
    private void updateQty(int quantity) {
        Locator incQuantityButton = page.getByTitle("Hinzufügen");

        for (int i = 0; i < quantity - 1; i++) {
            incQuantityButton.click();
        }
    }

    @Step("Verify product name: {expectedName}")
    private void verifyProductName(String expectedName){
        String actualTitle = page.locator("#product_detail [itemprop='name']").textContent().trim();
        Assertions.assertTrue(
            actualTitle.contains(expectedName), 
            String.format("Wrong product details page name: '%s'", actualTitle));
    }

    @Step("Verify unit price: {expectedPrice}")
    private void verifyUnitPrice(String expectedPrice) {
        Locator itemPrice = page.locator("#product_detail [data-oe-expression=\"combination_info['price']\"]");
        String priceText = itemPrice.textContent().trim();

        String expectedPriceNormalized = normalizePrice(expectedPrice);
        String actualPriceNormalized = normalizePrice(priceText);

        Assertions.assertEquals(
            expectedPriceNormalized, 
            actualPriceNormalized,
            String.format(
                "Unit price mismatch in details page! Expected: %s, Actual: %s", 
                expectedPriceNormalized, 
                actualPriceNormalized));
    }

    @Step("Add product to cart")
    private void addToCart() {
        page.locator("#add_to_cart").click();
        page.locator("#cart_products").waitFor();
    }

    @Step("Verify number of items in cart: {expectedNumberOfItems}")
    private void verifyCartItemCount(int expectedNumberOfItems){
        int actualNumberOfItems = page.locator("#cart_products tbody tr").count();

        Assertions.assertEquals(
            expectedNumberOfItems,
            actualNumberOfItems,
            String.format(
                "Unexpected number of products in cart, expected: %d, actual: %d",
                expectedNumberOfItems,
                actualNumberOfItems)
        );
    }

    @Step("Verify product details in cart for item: {expectedItem}")
    private void verifyCartProductDetails(TestData.CartItem expectedItem) {
        Locator cartRow = page.locator("#cart_products tbody tr");
        Locator productRow = cartRow.filter(
            new Locator.FilterOptions().setHas(
                page.locator(".td-product_name").getByRole(
                    AriaRole.LINK,
                    new Locator.GetByRoleOptions().setName(expectedItem.name())
                )
            )
        ).first();

        Assertions.assertTrue(
            productRow.count() == 1, 
            String.format("Product row not found in cart for: '%s'", expectedItem.name())
        );

        String actualName = productRow.locator(".td-product_name").textContent().trim();
        String actualQty = productRow.locator(".td-qty input").inputValue();
        String actualPrice = productRow.locator(".td-price[name='price']").textContent().trim();

        String actualPriceNormalized = normalizePrice(actualPrice);
        String expectedPriceNormalized = normalizePrice(expectedItem.unitPrice());

        int actualQtyInt = Integer.parseInt(actualQty);

        Assertions.assertTrue(
            actualName.contains(expectedItem.name()),
            String.format(
                "Wrong product in Cart: expected '%s', actual '%s'", 
                expectedItem.name(), 
                actualName)
        );

        Assertions.assertEquals(
            expectedItem.qty(), 
            actualQtyInt, 
            String.format(
                "Wrong quantity in Cart for '%s': expected '%d', actual '%d'", 
                expectedItem.name(), 
                expectedItem.qty(), 
                actualQtyInt)
        );

        Assertions.assertEquals(
            expectedPriceNormalized, 
            actualPriceNormalized, 
            String.format(
                "Wrong price in Cart for '%s': expected '%s', actual '%s'", 
                expectedItem.name(), 
                expectedPriceNormalized, 
                actualPriceNormalized)
        );
    }

    @Step("Verify cart totals - Subtotal: {subtotal}, Tax: {tax}, Total: {total}")
    private void verifyCartTotals(String subtotal, String tax, String total) {
        String subtotalText = page.locator("#order_total_untaxed .monetary_field").textContent().trim();
        String taxText = page.locator("#order_total_taxes .monetary_field").textContent().trim();
        String totalText = page.locator("#order_total .monetary_field").textContent().trim();

        String actualSubTotal = normalizePrice(subtotalText);
        String actualTax = normalizePrice(taxText);
        String actualTotal = normalizePrice(totalText);

        String expectedSubTotal = normalizePrice(subtotal);
        String expectedTax = normalizePrice(tax);
        String expectedTotal = normalizePrice(total);

        Assertions.assertEquals(
            expectedSubTotal, 
            actualSubTotal, 
            String.format(
                "Subtotal mismatch in cart page! expected: %s, actual: %s", 
                expectedSubTotal, 
                actualSubTotal)
        );

        Assertions.assertEquals(
            expectedTax, 
            actualTax, 
            String.format(
                "Tax mismatch in cart page! expected: %s, actual: %s", 
                expectedTax, 
                actualTax)
        );

        Assertions.assertEquals(
            expectedTotal, 
            actualTotal, 
            String.format(
                "Total mismatch in cart page! expected: %s, actual: %s", 
                expectedTotal, 
                actualTotal)
        );
    }

    private String normalizePrice(String price) {
        if (price == null) return "";
        
        return price
            .replace('\u00A0', ' ')      // non-breaking space -> normal space
            .replaceAll("\\s+", " ")     // collapse whitespace
            .trim();
    }
}