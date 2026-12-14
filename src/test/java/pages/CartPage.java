package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CartPage {
  private final Page page;

  public CartPage(Page page) {
    this.page = page;
  }

  public Locator title() {
    return page.getByTestId("title");
  }

  public Locator itemNames() {
    return page.getByTestId("inventory-item-name");
  }
}
