package example.quickstart.dto;

import java.time.Instant;

/** Outgoing representation of a note. */
public record NoteResponse(long id, String title, String text, Instant createdAt) {
  public static Builder builder() {
    return new Builder();
  }

  /** Fluent builder for the response DTO. */
  public static final class Builder {
    private long id;
    private String title;
    private String text;
    private Instant createdAt;

    public Builder id(long value) {
      id = value;
      return this;
    }

    public Builder title(String value) {
      title = value;
      return this;
    }

    public Builder text(String value) {
      text = value;
      return this;
    }

    public Builder createdAt(Instant value) {
      createdAt = value;
      return this;
    }

    public NoteResponse build() {
      return new NoteResponse(id, title, text, createdAt);
    }
  }
}
