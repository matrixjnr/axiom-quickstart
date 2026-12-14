package example.quickstart.config;

import com.jsgalactic.axiom.Axiom;
import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.application.ManagementOptions;
import com.jsgalactic.axiom.jdbc.Jdbc;
import com.jsgalactic.axiom.metrics.MetricsRegistry;
import com.jsgalactic.axiom.observability.Health;
import com.jsgalactic.axiom.openapi.OpenApi;
import com.jsgalactic.axiom.openapi.SecurityScheme;
import com.jsgalactic.axiom.openapi.ui.SwaggerUi;
import example.quickstart.dto.NewNoteRequest;
import example.quickstart.repository.JdbcNoteRepository;
import example.quickstart.security.BearerAccess;
import example.quickstart.security.DevTokens;
import example.quickstart.security.JwtSecurity;
import example.quickstart.service.NoteService;
import example.quickstart.web.AuthController;
import example.quickstart.web.NoteController;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

/**
 * Composition root. It owns no provider: the DataSource and the JWT secret come from the caller
 * (environment variables in {@code ApplicationConfig.main}), and every layer is wired here
 * explicitly.
 */
public final class ApplicationConfig {
  private ApplicationConfig() {}

  /** A configured, unstarted application with an open metrics scrape. */
  public static Application create(DataSource source, String jwtSecret, int managementPort) {
    return create(source, jwtSecret, managementPort, null);
  }

  /**
   * A configured, unstarted application.
   *
   * @param managementToken when set, /metrics requires it as a bearer token; health stays open
   */
  public static Application create(
      DataSource source, String jwtSecret, int managementPort, String managementToken) {
    schema(source);
    var app = Axiom.create();
    app.maxRequestBody(16 * 1024);
    app.metrics(MetricsRegistry.create());
    var jdbc = Jdbc.builder(app, source).maxConnections(4).build().register();
    Health.builder(app).build();
    var management = ManagementOptions.of(managementPort);
    if (managementToken != null && !managementToken.isBlank()) {
      management =
          management.toBuilder().metricsAccess(BearerAccess.require(managementToken)).build();
    }
    app.management(management);

    var security = new JwtSecurity(jwtSecret, ApplicationConfig.ISSUER, ApplicationConfig.AUDIENCE);
    var tokens = new DevTokens(jwtSecret, ISSUER, AUDIENCE);
    var service = new NoteService(new JdbcNoteRepository(jdbc.dataSource()));
    new AuthController(app, tokens).register();
    new NoteController(app, service, security).register();

    var openApi =
        OpenApi.builder("Quickstart Notes API", "1.0.0")
            .description("A layered Axiom starter with JWT security.")
            .securityScheme("bearer", SecurityScheme.bearer("JWT"))
            .rules(NewNoteRequest.class, NoteService.NEW_NOTE)
            .build();
    openApi.serve(app, "/openapi.json");
    openApi.serveSwagger(app, "/swagger.json");
    SwaggerUi.builder()
        .spec("OpenAPI 3.1", "/openapi.json")
        .spec("Swagger 2.0", "/swagger.json")
        .build()
        .register(app);
    return app;
  }

  /** Issuer and audience pinned by the JWT authenticator and the demo token issuer. */
  public static final String ISSUER = "axiom-quickstart";

  /** Audience of the notes API. */
  public static final String AUDIENCE = "notes-api";

  private static void schema(DataSource source) {
    try (Connection connection = source.getConnection();
        Statement statement = connection.createStatement()) {
      statement.execute(
          "CREATE TABLE IF NOT EXISTS notes (id BIGINT PRIMARY KEY, owner VARCHAR(100) NOT NULL, "
              + "title VARCHAR(120) NOT NULL, text VARCHAR(4000), created_at TIMESTAMP NOT NULL)");
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not create the notes schema", failure);
    }
  }
}
