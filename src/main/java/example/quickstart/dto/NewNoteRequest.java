package example.quickstart.dto;

/** Incoming representation for creating or replacing a note. */
public record NewNoteRequest(String title, String text) {
  public static Builder builder() {
    return new Builder();
  }

  /** Fluent builder for the request DTO. */
  public static final class Builder {
    private String title;
    private String text;

    public Builder title(String value) {
      title = value;
      return this;
    }

    public Builder text(String value) {
      text = value;
      return this;
    }

    public NewNoteRequest build() {
      return new NewNoteRequest(title, text);
    }
  }
}
