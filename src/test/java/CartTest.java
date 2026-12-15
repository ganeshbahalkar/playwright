import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;

public class CartTest extends BaseTest {
  private static final String BACKPACK = "Sauce Labs Backpack";
  private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

  private InventoryPage loggedInInventory() {
    return new LoginPage(page()).open().loginAs("standard_user", "secret_sauce");
  }

  @Test
  public void addSpecificProductsToCart() {
    InventoryPage inventory = loggedInInventory();
    inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT);

    assertThat(inventory.productButton(BACKPACK, "Remove")).isVisible();
    assertThat(inventory.productButton(BIKE_LIGHT, "Remove")).isVisible();
    assertThat(inventory.cartBadge()).hasText("3");
  }

  @Test
  public void cartShowsSelectedProducts() {
    InventoryPage inventory = loggedInInventory();
    inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT);
    CartPage cart = inventory.openCart();

    assertThat(cart.title()).hasText("Your Cart");
    assertThat(cart.itemNames()).hasText(new String[] {BACKPACK, BIKE_LIGHT});
  }

  @Test
  public void removingLastItemClearsBadge() {
    InventoryPage inventory = loggedInInventory();
    inventory.addToCart(BACKPACK);
    assertThat(inventory.cartBadge()).hasText("1");

    inventory.removeFromCart(BACKPACK);

    assertThat(inventory.cartBadge()).hasCount(0);
  }
}
