package factory;

import com.microsoft.playwright.*;
import config.Config;
import java.nio.file.Path;

public final class PlaywrightFactory {
  private static final ThreadLocal<Playwright> PW = new ThreadLocal<>();
  private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
  private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
  private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();

  private PlaywrightFactory() {}

  public static void start() {
    Playwright pw = Playwright.create();
    pw.selectors().setTestIdAttribute("data-test");

    BrowserType type =
        switch (Config.get("browser")) {
          case "firefox" -> pw.firefox();
          case "webkit" -> pw.webkit();
          default -> pw.chromium();
        };

    Browser browser = type.launch(new BrowserType.LaunchOptions().setHeadless(Config.headless()));
    BrowserContext ctx =
        browser.newContext(
            new Browser.NewContextOptions()
                .setBaseURL(Config.get("base.url"))
                .setRecordVideoDir(Path.of("target", "video-temp")));

    PW.set(pw);
    BROWSER.set(browser);
    CONTEXT.set(ctx);
    PAGE.set(ctx.newPage());
  }

  public static Page page() {
    return PAGE.get();
  }

  public static BrowserContext context() {
    return CONTEXT.get();
  }

  public static void stop() {
    try {
      Playwright pw = PW.get();
      if (pw != null) pw.close(); // also closes the browser and any open contexts
    } finally {
      PAGE.remove();
      CONTEXT.remove();
      BROWSER.remove();
      PW.remove();
    }
  }
}
