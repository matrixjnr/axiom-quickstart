package example.quickstart.security;

import com.jsgalactic.axiom.context.Middleware;
import com.jsgalactic.axiom.security.Security;
import com.jsgalactic.axiom.security.jwt.JwsAlgorithm;
import com.jsgalactic.axiom.security.jwt.JwtAuthenticator;
import java.nio.charset.StandardCharsets;

/**
 * Bearer-token security backed by {@code axiom-security-jwt}. Roles come from the token's {@code
 * roles} claim; the issuer and audience are pinned.
 */
public final class JwtSecurity {
  private final Security security;

  public JwtSecurity(String secret, String issuer, String audience) {
    var jwt =
        JwtAuthenticator.builder()
            .hmacKey(JwsAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
            .issuer(issuer)
            .audience(audience)
            .build();
    security = Security.of(jwt);
  }

  /** Requires a valid token. */
  public Middleware authenticated() {
    return security.authenticated();
  }

  /** Requires a valid token with the role. */
  public Middleware hasRole(String role) {
    return security.hasRole(role);
  }
}
