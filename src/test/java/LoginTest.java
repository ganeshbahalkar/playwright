import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

  // Reusable login helper
  private void login(String username, String password) {
    page.navigate("/");
    page.getByPlaceholder("Username").fill(username);
    page.getByPlaceholder("Password").fill(password);
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
  }

  // Test 1: Standard user login
  @Test
  public void standardUserCanLogin() {
    login("standard_user", "secret_sauce");
    assertThat(page).hasURL("/inventory.html");
    assertThat(page.getByTestId("title")).hasText("Products");
  }

  // Test 2: Locked out user login
  @Test
  public void lockedOutUserSeesError() {
    login("locked_out_user", "secret_sauce");
    Locator errorMessage = page.getByTestId("error");
    assertThat(errorMessage).containsText("Sorry, this user has been locked out.");
  }

  // Test 3: Guest cannot access inventory
  @Test
  public void guestCannotOpenInventory() {
    page.navigate("/inventory.html");
    Locator errorMessage = page.getByTestId("error");
    assertThat(errorMessage)
        .containsText("You can only access '/inventory.html' when you are logged in.");
  }
}
