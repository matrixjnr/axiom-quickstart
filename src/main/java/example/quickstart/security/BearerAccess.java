package example.quickstart.security;

import com.jsgalactic.axiom.context.Middleware;
import com.jsgalactic.axiom.error.UnauthorizedException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Requires a static bearer token, with constant-time comparison. */
public final class BearerAccess {
  private BearerAccess() {}

  /** Middleware that answers 401 unless the request carries {@code Authorization: Bearer token}. */
  public static Middleware require(String token) {
    var expected = token.getBytes(StandardCharsets.UTF_8);
    return (ctx, next) -> {
      var header = ctx.request().header("Authorization").orElse("");
      byte[] sent =
          header.regionMatches(true, 0, "Bearer ", 0, 7)
              ? header.substring(7).trim().getBytes(StandardCharsets.UTF_8)
              : new byte[0];
      if (!MessageDigest.isEqual(sent, expected)) {
        throw new UnauthorizedException("Bearer realm=\"management\"");
      }
      return next.run();
    };
  }
}
