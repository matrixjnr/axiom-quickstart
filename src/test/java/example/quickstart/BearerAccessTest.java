package example.quickstart;

import static org.assertj.core.api.Assertions.assertThat;

import com.jsgalactic.axiom.Axiom;
import com.jsgalactic.axiom.http.Body;
import com.jsgalactic.axiom.http.Request;
import com.jsgalactic.axiom.test.TestClient;
import example.quickstart.security.BearerAccess;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The management token policy: 401 without the exact bearer token, 200 with it. */
class BearerAccessTest {
  @Test
  void requiresTheExactBearerToken() throws Exception {
    var app = Axiom.create();
    app.get("/metrics", ctx -> "scrape", BearerAccess.require("s3cret"));
    try (var client = TestClient.start(app)) {
      assertThat(client.get("/metrics").status()).isEqualTo(401);
      assertThat(
              client
                  .execute(
                      new Request(
                          "GET", "/metrics", Map.of("Authorization", "Bearer wrong"),
                          Body.empty()))
                  .status())
          .isEqualTo(401);
      var ok =
          client.execute(
              new Request(
                  "GET", "/metrics", Map.of("Authorization", "Bearer s3cret"),
                  Body.empty()));
      assertThat(ok.status()).isEqualTo(200);
      assertThat(ok.body()).isEqualTo("scrape");
    }
  }
}
