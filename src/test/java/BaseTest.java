import com.microsoft.playwright.*;
import org.testng.annotations.*;

public class BaseTest {
  protected Page page;
  private Playwright playwright;
  private Browser browser;
  private BrowserContext context;

  @BeforeClass(alwaysRun = true)
  public void launchBrowser() {
    playwright = Playwright.create();
    playwright.selectors().setTestIdAttribute("data-test");
    boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
    browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
  }

  @BeforeMethod(alwaysRun = true)
  public void createContext() {
    context =
        browser.newContext(
            new Browser.NewContextOptions().setBaseURL("https://www.saucedemo.com/"));
    page = context.newPage();
  }

  @AfterMethod(alwaysRun = true)
  public void closeContext() {
    if (context != null) context.close();
  }

  @AfterClass(alwaysRun = true)
  public void closeBrowser() {
    if (browser != null) browser.close();
    if (playwright != null) playwright.close();
  }
}
