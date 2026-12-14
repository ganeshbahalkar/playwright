package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class InventoryPage {

  private final Page page;

  public InventoryPage(Page page) {
    this.page = page;
  }

  public Locator title() {
    return page.getByTestId("title");
  }

  public Locator cartBadge() {
    return page.getByTestId("shopping-cart-badge");
  }

  public Locator productCard(String name) {
    return page.getByTestId("inventory-item")
        .filter(
            new Locator.FilterOptions()
                .setHas(page.getByText(name, new Page.GetByTextOptions().setExact(true))));
  }

  public Locator productButton(String productName, String buttonName) {
    return productCard(productName)
        .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(buttonName));
  }

  public InventoryPage addToCart(String productName) {
    productButton(productName, "Add to cart").click();
    return this;
  }

  public InventoryPage removeFromCart(String productName) {
    productButton(productName, "Remove").click();
    return this;
  }

  public CartPage openCart() {
    page.getByTestId("shopping-cart-link").click();
    return new CartPage(page);
  }
}
