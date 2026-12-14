package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {
  private final Page page;
  private final Locator username;
  private final Locator password;
  private final Locator loginButton;
  private final Locator error;

  public LoginPage(Page page) {
    this.page = page;
    this.username = page.getByPlaceholder("username");
    this.password = page.getByPlaceholder("password");
    this.loginButton =
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
    this.error = page.getByTestId("error");
  }

  public LoginPage open() {
    page.navigate("/");
    return this;
  }

  public InventoryPage loginAs(String user, String pass) {
    username.fill(user);
    password.fill(pass);
    loginButton.click();
    return new InventoryPage(page);
  }

  public Locator errorMessage() {
    return error;
  }
}
