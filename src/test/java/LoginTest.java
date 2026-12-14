import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;

public class LoginTest extends BaseTest {

  // Test 1: Standard user login
  @Test
  public void standardUserCanLogin() {
    InventoryPage inventory = new LoginPage(page()).open().loginAs("standard_user", "secret_sauce");
    assertThat(page()).hasURL("/inventory.html");
    assertThat(inventory.title()).hasText("Products");
  }

  // Test 2: Locked out user login
  @Test
  public void lockedOutUserSeesError() {
    LoginPage login = new LoginPage(page()).open();
    login.loginAs("locked_out_user", "secret_sauce");
    assertThat(login.errorMessage()).containsText("Sorry, this user has been locked out.");
  }

  // Test 3: Guest cannot access inventory
  @Test
  public void guestCannotOpenInventory() {
    page().navigate("/inventory.html");
    assertThat(new LoginPage(page()).errorMessage())
        .containsText("You can only access '/inventory.html' when you are logged in.");
  }
}
