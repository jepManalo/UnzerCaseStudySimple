
public class TestData {

    public static final String URL = "https://portal.tillhub.com/shop";

    // ---- product details ----
    public static final String PRODUCT_SEARCH_NAME = "Rollen";
    public static final String BELEGROLLEN_STRING = "Belegrollen";

    public record CartItem(String name, int qty, String unitPrice) {}
    public static final CartItem BELEGROLLEN =
        new CartItem("Belegrollen POS Go & Unzer", 5, "34,90 €");
    public static final CartItem SCHULUNG =
        new CartItem("Schulung der Tillhub Kasse", 1, "99,00 €");
    public static final CartItem LENOVO_TAB =
        new CartItem("Lenovo Tab M", 1, "199,00 €");
    public static final CartItem[] EXPECTED_PRODUCTS = {
        BELEGROLLEN,
        SCHULUNG,
        LENOVO_TAB
    };

    // ---- category names ----
    public static final String CATEGORY_HARDWARE = "Hardware";
    public static final String CATEGORY_SERVICES = "Services";

    // ---- expected cart values ----
    public static final String SUBTOTAL = "472,50 €";
    public static final String TAX = "89,78 €";
    public static final String TOTAL = "562,28 €";
}