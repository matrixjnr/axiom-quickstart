package example.quickstart.repository;

import example.quickstart.domain.Note;
import java.util.List;
import java.util.Optional;

/** Persistence operations for notes; no HTTP or security types leak in here. */
public interface NoteRepository {
  long save(Note note);

  Optional<Note> findById(long id);

  List<Note> findByOwner(String owner);

  boolean update(Note note);

  boolean delete(long id, String owner);
}
