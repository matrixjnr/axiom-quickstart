package example.quickstart.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jsgalactic.axiom.error.NotFoundException;
import com.jsgalactic.axiom.error.ValidationException;
import example.quickstart.QuickstartApplication;
import example.quickstart.config.ApplicationConfig;
import example.quickstart.dto.NewNoteRequest;
import example.quickstart.repository.JdbcNoteRepository;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

/** Service rules against a real H2 database, not a fake repository. */
class NoteServiceTest {
  /** Builds the schema through the composition root, then closes it again. */
  private static NoteService service(DataSource source) {
    ApplicationConfig.create(source, "test-secret-that-is-at-least-32-bytes", 0).close();
    return new NoteService(new JdbcNoteRepository(source));
  }

  @Test
  void createsListsUpdatesAndDeletesOwnNotes() {
    try (var source = QuickstartApplication.dataSource()) {
      var service = service(source);
      var created =
          service.create("reader", NewNoteRequest.builder().title("First").text("hello").build());
      assertThat(service.find("reader", created.id()).title()).isEqualTo("First");
      assertThat(service.list("reader")).containsExactly(created);

      var updated =
          service.update("reader", created.id(), NewNoteRequest.builder().title("Second").build());
      assertThat(updated.title()).isEqualTo("Second");
      assertThat(updated.createdAt()).isEqualTo(created.createdAt());

      service.delete("reader", created.id());
      assertThat(service.list("reader")).isEmpty();
      assertThatThrownBy(() -> service.find("reader", created.id()))
          .isInstanceOf(NotFoundException.class);
    }
  }

  @Test
  void anotherOwnerCannotReadUpdateOrDelete() {
    try (var source = QuickstartApplication.dataSource()) {
      var service = service(source);
      var created = service.create("reader", NewNoteRequest.builder().title("Mine").build());
      assertThatThrownBy(() -> service.find("other", created.id()))
          .isInstanceOf(NotFoundException.class);
      assertThatThrownBy(
              () ->
                  service.update(
                      "other", created.id(), NewNoteRequest.builder().title("x").build()))
          .isInstanceOf(NotFoundException.class);
      assertThatThrownBy(() -> service.delete("other", created.id()))
          .isInstanceOf(NotFoundException.class);
      assertThat(service.find("reader", created.id()).title()).isEqualTo("Mine");
    }
  }

  @Test
  void rejectsInvalidBodiesBeforeWriting() {
    try (var source = QuickstartApplication.dataSource()) {
      var service = service(source);
      assertThatThrownBy(
              () -> service.create("reader", NewNoteRequest.builder().title(" ").build()))
          .isInstanceOf(ValidationException.class);
      assertThat(service.list("reader")).isEmpty();
    }
  }
}
