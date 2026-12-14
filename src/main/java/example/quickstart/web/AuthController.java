package example.quickstart.web;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.error.UnauthorizedException;
import com.jsgalactic.axiom.routing.RouteDoc;
import example.quickstart.security.DevTokens;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/** Demo login endpoint that issues a JWT. Replace it with your identity provider. */
public final class AuthController {
  private final Application app;
  private final DevTokens tokens;

  public AuthController(Application app, DevTokens tokens) {
    this.app = app;
    this.tokens = tokens;
  }

  public void register() {
    var login =
        app.post(
            "/auth/token",
            ctx -> {
              var body = ctx.body(LoginRequest.class);
              var expected = DevTokens.USERS.get(body.username());
              if (expected == null
                  || !MessageDigest.isEqual(
                      expected.getBytes(StandardCharsets.UTF_8),
                      String.valueOf(body.password()).getBytes(StandardCharsets.UTF_8))) {
                throw new UnauthorizedException(
                    "Bearer realm=\"quickstart\"", "invalid_credentials");
              }
              return ctx.json(
                  Map.of("token", tokens.issue(body.username(), DevTokens.rolesOf(body.username()))));
            });
    app.describe(
        login,
        RouteDoc.summary("Issue a demo token")
            .tags("auth")
            .operationId("issueToken")
            .requestBody(LoginRequest.class)
            .response(200, "A bearer token"));
  }

  /** Demo credentials; a real application would look the user up in a store. */
  public record LoginRequest(String username, String password) {}
}
