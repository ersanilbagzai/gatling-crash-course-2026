package example;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

public class ShopSimulation extends Simulation {

  // Load shape from system properties: -DusersPerSec=2 -Dduration=60
  // Reference: https://docs.gatling.io/guides/passing-parameters/
  private static final int USERS_PER_SEC = Integer.getInteger("usersPerSec", 1);
  private static final int DURATION_SEC = Integer.getInteger("duration", 30);

  // Define HTTP configuration
  // Reference: https://docs.gatling.io/reference/script/protocols/http/protocol/
  private static final HttpProtocolBuilder httpProtocol = http.baseUrl("https://api-ecomm.gatling.io")
      .acceptHeader("application/json")
      .userAgentHeader(
          "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36");

  // Test data: src/test/resources/data/search.csv, one row per feed
  private static final FeederBuilder<String> searchFeeder = csv("data/search.csv").circular();

  // Define scenario
  // Reference: https://docs.gatling.io/reference/script/core/scenario/
  private static final ScenarioBuilder scenario = scenario("Scenario")
      .exec(http("Session").get("/session").check(status().is(200)))
      .pause(1, 3)
      .feed(searchFeeder)
      .exec(http("Search products").get("/products").queryParam("search", "#{term}")
          .check(status().is(200))
          .check(jsonPath("$.products[0].id").saveAs("productId")))
      .pause(1, 3)
      .exec(http("Get product").get("/products/#{productId}").check(status().is(200)));

  // Define assertions
  // Reference: https://docs.gatling.io/reference/script/core/assertions/
  private static final Assertion assertion = global().failedRequests().count().lt(1L);
  // p95 of ALL response times (OK and KO), in milliseconds: baseline 729 + headroom
  private static final Assertion p95Assertion = global().responseTime().percentile(95.0).lt(800);

  // Define injection profile and execute the test
  // Reference: https://docs.gatling.io/reference/script/core/injection/
  {
    setUp(scenario.injectOpen(constantUsersPerSec(USERS_PER_SEC).during(DURATION_SEC)))
        .assertions(assertion, p95Assertion)
        .protocols(httpProtocol);
  }
}
