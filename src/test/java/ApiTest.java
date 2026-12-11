import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import java.io.IOException;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ApiTest {
  private static final String API_BASE_URL = "https://jsonplaceholder.typicode.com";
  private final ObjectMapper objectMapper = new ObjectMapper();
  private Playwright playwright;
  private APIRequestContext apiRequest;

  @BeforeClass(alwaysRun = true)
  public void setup() {
    playwright = Playwright.create();
    apiRequest =
        playwright
            .request()
            .newContext(new APIRequest.NewContextOptions().setBaseURL(API_BASE_URL));
  }

  @AfterClass(alwaysRun = true)
  public void closeApi() {
    if (apiRequest != null) apiRequest.dispose();
    if (playwright != null) playwright.close();
  }

  @Test
  public void getPostById() throws IOException {
    APIResponse response = apiRequest.get("/posts/1");

    assertThat(response).isOK();
    JsonNode json = objectMapper.readTree(response.text());
    Assert.assertEquals(json.get("userId").asInt(), 1);
    Assert.assertEquals(json.get("id").asInt(), 1);
  }

  @Test
  public void createPost() throws IOException {
    String expectedTitle = "Playwright API Automation";
    Map<String, Object> requestBody =
        Map.of(
            "title",
            expectedTitle,
            "body",
            "Testing POST request using Playwright Java",
            "userId",
            1);

    APIResponse response = apiRequest.post("/posts", RequestOptions.create().setData(requestBody));

    Assert.assertEquals(response.status(), 201);
    JsonNode json = objectMapper.readTree(response.text());
    Assert.assertEquals(json.get("title").asText(), expectedTitle);
  }

  @Test
  public void getNonExistingPost() {
    APIResponse response = apiRequest.get("/posts/999999");

    Assert.assertEquals(response.status(), 404);
  }
}
