import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TrickyElementsTest extends BaseTest {
  private static final String BASE_URL = "https://the-internet.herokuapp.com";

  @Test
  public void verifyNestedFrames() {
    page().navigate(BASE_URL + "/nested_frames");
    FrameLocator middleFrame =
        page().frameLocator("frame[name='frame-top']").frameLocator("frame[name='frame-middle']");
    assertThat(middleFrame.locator("body")).containsText("MIDDLE");
  }

  @Test
  public void verifyNewTab() {
    page().navigate(BASE_URL + "/windows");
    Page popup =
        page()
            .waitForPopup(() ->
                page()
                    .getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Click Here"))
                    .click());

    assertThat(popup.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("New Window")))
        .isVisible();
  }

  @Test
  public void verifyConfirmDialogDismiss() {
    page().navigate(BASE_URL + "/javascript_alerts");
    page().onceDialog(Dialog::dismiss);
    page()
        .getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Click for JS Confirm"))
        .click();
    assertThat(page().locator("#result")).hasText("You clicked: Cancel");
  }

  @Test
  public void verifyPromptDialog() {
    page().navigate(BASE_URL + "/javascript_alerts");
    String name = "Ganesh";
    page().onceDialog(dialog -> dialog.accept(name));
    page()
        .getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Click for JS Prompt"))
        .click();
    assertThat(page().locator("#result")).hasText("You entered: " + name);
  }

  @Test
  public void verifyFileUpload() throws IOException {
    page().navigate(BASE_URL + "/upload");
    String fileName = "Playwright-upload-test.txt";
    Path uploadFile = Path.of("target", "test-files", fileName);
    Files.createDirectories(uploadFile.getParent());
    Files.writeString(uploadFile, "This file was created by Playwright automation test.");
    page().locator("#file-upload").setInputFiles(uploadFile);
    page().getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Upload")).click();
    assertThat(
            page()
                .getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("File Uploaded!")))
        .isVisible();
    assertThat(page().locator("#uploaded-files")).hasText(fileName);
  }

  @Test
  public void verifyFileDownload() throws IOException {
    page().navigate(BASE_URL + "/download");
    Locator downloadLink = page().locator("#content a").nth(0);
    Download download = page().waitForDownload(downloadLink::click);
    Path downloadDirectory = Path.of("target", "downloads");
    Files.createDirectories(downloadDirectory);
    Path downloadedFile = downloadDirectory.resolve(download.suggestedFilename());
    download.saveAs(downloadedFile);
    Assert.assertTrue(
        Files.exists(downloadedFile), "Downloaded file does not exist: " + downloadedFile);
  }

  @Test
  public void verifyShadowDomText() {
    page().navigate(BASE_URL + "/shadowdom");
    Locator listItem =
        page()
            .getByRole(AriaRole.LISTITEM)
            .filter(new Locator.FilterOptions().setHasText("Let's have some different text!"));
    assertThat(listItem).isVisible();
  }
}
