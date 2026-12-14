package example.quickstart.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Mints HS256 tokens for the demo login endpoint using only the JDK. A real deployment issues
 * tokens from its identity provider and uses {@code JwksSource} for key rotation instead.
 */
public final class DevTokens {
  private static final Base64.Encoder BASE64 = Base64.getUrlEncoder().withoutPadding();
  private final byte[] secret;
  private final String issuer;
  private final String audience;

  public DevTokens(String secret, String issuer, String audience) {
    this.secret = secret.getBytes(StandardCharsets.UTF_8);
    this.issuer = issuer;
    this.audience = audience;
  }

  /** Issues a one-hour token for the subject with its roles. */
  public String issue(String subject, String roles) {
    long now = Instant.now().getEpochSecond();
    var header = BASE64.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    var payload = BASE64.encodeToString(
        ("{\"iss\":\"" + issuer + "\",\"aud\":\"" + audience + "\",\"sub\":\"" + subject
            + "\",\"roles\":\"" + roles + "\",\"iat\":" + now + ",\"exp\":" + (now + 3600) + "}")
            .getBytes(StandardCharsets.UTF_8));
    var signingInput = header + "." + payload;
    return signingInput + "." + BASE64.encodeToString(sign(signingInput));
  }

  private byte[] sign(String input) {
    try {
      var mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret, "HmacSHA256"));
      return mac.doFinal(input.getBytes(StandardCharsets.US_ASCII));
    } catch (GeneralSecurityException failure) {
      throw new IllegalStateException("Could not sign the demo token", failure);
    }
  }

  /** The demo accounts of the login endpoint; a real application replaces this with a user store. */
  public static final Map<String, String> USERS = Map.of("reader", "read-dev", "admin", "admin-dev");

  /** Roles of a demo account. */
  public static String rolesOf(String user) {
    return user.equals("admin") ? "admin reader" : "reader";
  }
}
