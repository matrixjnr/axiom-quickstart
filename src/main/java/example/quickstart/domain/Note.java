package example.quickstart.domain;

import example.quickstart.dto.NoteResponse;
import java.time.Instant;

/** Persistent note entity; the web layer maps it to a {@link NoteResponse}. */
public final class Note {
  private final long id;
  private final String owner;
  private final String title;
  private final String text;
  private final Instant createdAt;

  private Note(Builder builder) {
    id = builder.id;
    owner = builder.owner;
    title = builder.title;
    text = builder.text;
    createdAt = builder.createdAt;
  }

  public static Builder builder() {
    return new Builder();
  }

  public long id() {
    return id;
  }

  public String owner() {
    return owner;
  }

  public String title() {
    return title;
  }

  public String text() {
    return text;
  }

  public Instant createdAt() {
    return createdAt;
  }

  public NoteResponse toResponse() {
    return NoteResponse.builder()
        .id(id)
        .title(title)
        .text(text)
        .createdAt(createdAt)
        .build();
  }

  /** Builder for the persistent entity. */
  public static final class Builder {
    private long id;
    private String owner;
    private String title;
    private String text;
    private Instant createdAt;

    public Builder id(long value) {
      id = value;
      return this;
    }

    public Builder owner(String value) {
      owner = value;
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

    public Note build() {
      return new Note(this);
    }
  }
}
