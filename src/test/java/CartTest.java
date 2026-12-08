import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.Test;

public class CartTest extends BaseTest {
  private static final String BACKPACK = "Sauce Labs Backpack";
  private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

  private void login() {
    page.navigate("/");
    page.getByPlaceholder("Username").fill("standard_user");
    page.getByPlaceholder("Password").fill("secret_sauce");
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    assertThat(page.getByTestId("title")).hasText("Products");
  }

  private Locator productCard(String name) {
    return page.getByTestId("inventory-item")
        .filter(
            new Locator.FilterOptions()
                .setHas(page.getByText(name, new Page.GetByTextOptions().setExact(true))));
  }

  private Locator cardButton(String productName, String buttonName) {
    return productCard(productName)
        .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(buttonName));
  }

  // Reusable product selection helper
  private void addToCart(String productName) {
    cardButton(productName, "Add to cart").click();
  }

  private Locator cartBadge() {
    return page.getByTestId("shopping-cart-badge");
  }

  @Test
  public void addSpecificProductsToCart() {
    login();
    addToCart(BACKPACK);
    addToCart(BIKE_LIGHT);
    assertThat(cardButton(BACKPACK, "Remove")).isVisible();
    assertThat(cardButton(BIKE_LIGHT, "Remove")).isVisible();
    assertThat(cartBadge()).hasText("2");
  }

  @Test
  public void cartShowsSelectedProducts() {
    login();
    addToCart(BACKPACK);
    addToCart(BIKE_LIGHT);

    // Open shopping cart
    page.getByTestId("shopping-cart-link").click();

    assertThat(page.getByTestId("title")).hasText("Your Cart");

    // Verify both product names with one list assertion
    assertThat(page.getByTestId("inventory-item-name"))
        .hasText(new String[] {BACKPACK, BIKE_LIGHT});
  }

  @Test
  public void removingLastItemClearsBadge() {
    login();
    addToCart(BACKPACK);
    assertThat(cartBadge()).hasText("1");
    cardButton(BACKPACK, "Remove").click();
    assertThat(cartBadge()).hasCount(0);
  }
}
