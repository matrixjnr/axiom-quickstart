package example.quickstart;

import static org.assertj.core.api.Assertions.assertThat;

import com.jsgalactic.axiom.http.Body;
import com.jsgalactic.axiom.http.Request;
import com.jsgalactic.axiom.http.Response;
import com.jsgalactic.axiom.test.TestClient;
import example.quickstart.config.ApplicationConfig;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** The assembled application through the in-memory dispatcher: JWT auth, CRUD and roles. */
class NotesApiTest {
  private static final Pattern TOKEN = Pattern.compile("\"token\":\"([^\"]+)\"");

  private static String login(TestClient client, String user, String password) throws Exception {
    var response =
        client.post(
            "/auth/token",
            "application/json",
            "{\"username\":\"" + user + "\",\"password\":\"" + password + "\"}");
    assertThat(response.status()).isEqualTo(200);
    var text =
        response.body() instanceof byte[] bytes
            ? new String(bytes, StandardCharsets.UTF_8)
            : (String) response.body();
    var matcher = TOKEN.matcher(text);
    assertThat(matcher.find()).isTrue();
    return matcher.group(1);
  }

  private static Response send(
      TestClient client, String token, String method, String path, String json) throws Exception {
    var headers =
        token == null ? Map.<String, String>of() : Map.of("Authorization", "Bearer " + token);
    var body =
        json == null
            ? Body.empty()
            : Body.of("application/json", json.getBytes(StandardCharsets.UTF_8));
    return client.execute(new Request(method, path, headers, body));
  }

  @Test
  void tokensGateEveryNoteRouteAndRolesSeparateAdmin() throws Exception {
    try (var source = QuickstartApplication.dataSource()) {
      var app = ApplicationConfig.create(source, "test-secret-that-is-at-least-32-bytes", 0);
      try (var client = TestClient.start(app)) {
        assertThat(send(client, null, "GET", "/notes", null).status()).isEqualTo(401);
        assertThat(send(client, "not-a-token", "GET", "/notes", null).status()).isEqualTo(401);
        assertThat(
                client
                    .post(
                        "/auth/token",
                        "application/json",
                        "{\"username\":\"reader\",\"password\":\"wrong\"}")
                    .status())
            .isEqualTo(401);

        var reader = login(client, "reader", "read-dev");
        var admin = login(client, "admin", "admin-dev");

        var created =
            send(client, reader, "POST", "/notes", "{\"title\":\"Wire\",\"text\":\"hello\"}");
        assertThat(created.status()).isEqualTo(201);

        var listed = send(client, reader, "GET", "/notes", null).body();
        assertThat(listed instanceof byte[] bytes ? new String(bytes, StandardCharsets.UTF_8) : listed)
            .asString()
            .contains("Wire");
        assertThat(send(client, reader, "GET", "/admin/notes/reader", null).status())
            .isEqualTo(403);
        assertThat(send(client, admin, "GET", "/admin/notes/reader", null).status())
            .isEqualTo(200);
        assertThat(send(client, reader, "POST", "/notes", "{\"title\":\" \"}").status())
            .isEqualTo(422);
      }
    }
  }
}
