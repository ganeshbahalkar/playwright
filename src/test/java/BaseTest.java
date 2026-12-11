import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Cookie;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.testng.ITestResult;
import org.testng.annotations.*;

public class BaseTest {
  protected Page page;
  protected BrowserContext context;
  private Playwright playwright;
  private Browser browser;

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
            new Browser.NewContextOptions()
                .setBaseURL("https://www.saucedemo.com")
                .setRecordVideoDir(Path.of("target", "video-temp")));
    context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
    page = context.newPage();
  }

  @AfterMethod(alwaysRun = true)
  public void captureArtifacts(ITestResult result) throws IOException {
    boolean failed = result.getStatus() == ITestResult.FAILURE;
    String name =
        result.getTestClass().getRealClass().getSimpleName()
            + "_"
            + result.getMethod().getMethodName();
    Video video = page != null ? page.video() : null;

    if (failed && page != null) {
      Path screenshot = Path.of("target", "screenshots", name + ".png");
      Files.createDirectories(screenshot.getParent());
      page.screenshot(new Page.ScreenshotOptions().setPath(screenshot).setFullPage(true));
    }
    if (context != null) {
      if (failed) {
        Path trace = Path.of("target", "traces", name + ".zip");
        Files.createDirectories(trace.getParent());
        context.tracing().stop(new Tracing.StopOptions().setPath(trace));
      } else {
        context.tracing().stop();
      }
      context.close(); // must close before saving the video
    }
    if (video != null) {
      if (failed) {
        Path videoPath = Path.of("target", "videos", name + ".webm");
        Files.createDirectories(videoPath.getParent());
        video.saveAs(videoPath);
      }
      video.delete();
    }
  }

  @AfterClass(alwaysRun = true)
  public void closeBrowser() {
    if (playwright != null) playwright.close(); // also closes the browser
  }

  protected void loginViaCookie(String username) {
    context.addCookies(
        List.of(new Cookie("session-username", username).setUrl("https://www.saucedemo.com")));
  }
}
