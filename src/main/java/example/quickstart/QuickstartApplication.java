package example.quickstart;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.lifecycle.Server;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import example.quickstart.config.ApplicationConfig;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Entry point: reads configuration from the environment and serves the notes API on port 8080. */
public final class QuickstartApplication {
  private QuickstartApplication() {}

  /** Default dev secret; 32 bytes is the minimum for HS256. Override it in any real deployment. */
  private static final String DEV_SECRET = "dev-only-secret-change-me-32bytes!";

  /** In-memory H2 pool; replace it with your database in production. */
  public static HikariDataSource dataSource() {
    var config = new HikariConfig();
    config.setJdbcUrl("jdbc:h2:mem:quickstart-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    config.setDriverClassName("org.h2.Driver");
    config.setUsername("sa");
    config.setMaximumPoolSize(4);
    return new HikariDataSource(config);
  }

  /** The secret from {@code AXIOM_JWT_SECRET}, or the dev default. */
  public static String jwtSecret() {
    var configured = System.getenv("AXIOM_JWT_SECRET");
    if (configured == null || configured.isBlank()) {
      return DEV_SECRET;
    }
    if (configured.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalArgumentException("AXIOM_JWT_SECRET must be at least 32 bytes");
    }
    return configured;
  }

  /** Port of the API listener, {@code PORT} or 8080. */
  public static int port() {
    return Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
  }

  /** Port of the health and metrics listener, {@code MANAGEMENT_PORT} or an allocated port. */
  public static int managementPort() {
    return Integer.parseInt(System.getenv().getOrDefault("MANAGEMENT_PORT", "0"));
  }

  public static void main(String[] args) throws Exception {
    try (var source = dataSource()) {
      Application app =
          ApplicationConfig.create(
                  source, jwtSecret(), managementPort(), System.getenv("MANAGEMENT_TOKEN"))
              .closeOnJvmShutdown();
      Server server = app.listen(port());
      System.out.println("Notes API on http://127.0.0.1:" + server.localAddress().getPort());
      System.out.println(
          "Management on http://127.0.0.1:"
              + app.managementServer().orElseThrow().localAddress().getPort());
      server.termination().toCompletableFuture().join();
    }
  }
}
