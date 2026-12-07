import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.Test;

public class SessionIsolationTest {
  @Test
  public void testSessionIsolation() {
    try (Playwright playwright = Playwright.create()) {
      // Configure test ID attribute
      playwright.selectors().setTestIdAttribute("data-test");
      // Launch one browser
      Browser browser =
          playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
      // Create two independent contexts
      BrowserContext contextA = browser.newContext();
      BrowserContext contextB = browser.newContext();

      try {
        // =================================
        // CONTEXT A - AUTHENTICATED USER
        // =================================

        Page pageA = contextA.newPage();

        pageA.navigate("https://www.saucedemo.com/");

        // Login
        pageA.getByPlaceholder("Username").fill("standard_user");

        pageA.getByPlaceholder("Password").fill("secret_sauce");

        pageA.getByTestId("login-button").click();
        // Assert Products title
        assertThat(pageA.getByTestId("title")).hasText("Products");

        // =================================
        // CONTEXT B - UNAUTHENTICATED USER
        // =================================

        Page pageB = contextB.newPage();

        // Directly navigate to inventory page
        pageB.navigate("https://www.saucedemo.com/inventory.html");

        // Assert Login button is visible
        assertThat(pageB.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")))
            .isVisible();
        // Assert error message
        assertThat(pageB.getByTestId("error"))
            .containsText("You can only access '/inventory.html' when you are logged in");

      } finally {
        contextA.close();
        contextB.close();

        browser.close();
      }
    }
  }
}
