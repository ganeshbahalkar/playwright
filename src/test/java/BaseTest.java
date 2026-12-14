import static factory.PlaywrightFactory.context;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Cookie;
import config.Config;
import factory.PlaywrightFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.testng.ITestResult;
import org.testng.annotations.*;

public class BaseTest {

  @BeforeMethod(alwaysRun = true)
  public void setUp() {
    PlaywrightFactory.start();
    context().tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
    System.out.println(Thread.currentThread().getName() + " -> " + System.identityHashCode(page()));
  }

  @AfterMethod(alwaysRun = true)
  public void tearDown(ITestResult result) throws IOException {
    Page page = PlaywrightFactory.page();
    BrowserContext context = PlaywrightFactory.context();
    Video video = page != null ? page.video() : null;
    boolean failed = result.getStatus() == ITestResult.FAILURE;
    String name =
        result.getTestClass().getRealClass().getSimpleName()
            + "_"
            + result.getMethod().getMethodName();
    try {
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
    } finally {
      PlaywrightFactory.stop();
    }
  }

  protected Page page() {
    return PlaywrightFactory.page();
  }

  protected BrowserContext context() {
    return PlaywrightFactory.context();
  }

  protected void loginViaCookie(String username) {
    context()
        .addCookies(
            List.of(new Cookie("session-username", username).setUrl(Config.get("base.url"))));
  }
}
