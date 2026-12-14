package example.quickstart.service;

import static com.jsgalactic.axiom.validation.Rule.maxLength;
import static com.jsgalactic.axiom.validation.Rule.notBlank;

import com.jsgalactic.axiom.error.NotFoundException;
import com.jsgalactic.axiom.validation.Rules;
import com.jsgalactic.axiom.validation.Validation;
import example.quickstart.domain.Note;
import example.quickstart.dto.NewNoteRequest;
import example.quickstart.dto.NoteResponse;
import example.quickstart.repository.NoteRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Business rules for notes. It never imports HTTP types. */
public final class NoteService {
  public static final Rules<NewNoteRequest> NEW_NOTE =
      Rules.of(NewNoteRequest.class)
          .field("title", NewNoteRequest::title, notBlank(), maxLength(120))
          .field("text", NewNoteRequest::text, maxLength(4000));

  private final NoteRepository notes;

  public NoteService(NoteRepository notes) {
    this.notes = notes;
  }

  public NoteResponse create(String owner, NewNoteRequest request) {
    Validation.require(NEW_NOTE, request);
    var note =
        Note.builder()
            .id(System.nanoTime() & 0x7fffffffffffffffL)
            .owner(owner)
            .title(request.title())
            .text(request.text())
            // Millisecond precision survives a round trip through common SQL timestamp types.
            .createdAt(Instant.now().truncatedTo(ChronoUnit.MILLIS))
            .build();
    notes.save(note);
    return note.toResponse();
  }

  public NoteResponse find(String owner, long id) {
    return owned(owner, id).toResponse();
  }

  public List<NoteResponse> list(String owner) {
    return notes.findByOwner(owner).stream().map(Note::toResponse).toList();
  }

  public NoteResponse update(String owner, long id, NewNoteRequest request) {
    Validation.require(NEW_NOTE, request);
    var existing = owned(owner, id);
    var updated =
        Note.builder()
            .id(existing.id())
            .owner(existing.owner())
            .title(request.title())
            .text(request.text())
            .createdAt(existing.createdAt())
            .build();
    if (!notes.update(updated)) {
      throw new NotFoundException("note_not_found");
    }
    return updated.toResponse();
  }

  public void delete(String owner, long id) {
    if (!notes.delete(id, owner)) {
      throw new NotFoundException("note_not_found");
    }
  }

  private Note owned(String owner, long id) {
    return notes.findById(id)
        .filter(note -> note.owner().equals(owner))
        .orElseThrow(() -> new NotFoundException("note_not_found"));
  }
}
