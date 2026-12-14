import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Route;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NetworkTest extends BaseTest {

  @Test
  public void mockTodoResponse() {
    String mockedTitle = "My Mocked Todo";
    String body =
        """
        {"userId":1,"id":1,"title":"%s","completed":true}
        """
            .formatted(mockedTitle);

    context()
        .route(
            "**/todos/1",
            route ->
                route.fulfill(
                    new Route.FulfillOptions()
                        .setStatus(200)
                        .setContentType("application/json")
                        .setBody(body)));

    page().navigate("https://jsonplaceholder.typicode.com/");
    Object result = page().evaluate("fetch('/todos/1').then(r => r.json())");

    Map<?, ?> responseMap = (Map<?, ?>) result;
    Assert.assertEquals(responseMap.get("title"), mockedTitle);
    Assert.assertEquals(responseMap.get("completed"), true);
  }

  @Test
  public void abortImagesAndLoginViaCookie() {
    context()
        .route(
            "**/*",
            route -> {
              if ("image".equals(route.request().resourceType())) {
                route.abort();
              } else {
                route.resume();
              }
            });

    loginViaCookie("standard_user");
    page().navigate("/inventory.html");

    assertThat(page().getByTestId("title")).hasText("Products");
    assertThat(page().getByTestId("inventory-item")).hasCount(6);
  }
}
