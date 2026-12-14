package example.quickstart.repository;

import example.quickstart.domain.Note;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** JDBC implementation over an application-owned DataSource. */
public final class JdbcNoteRepository implements NoteRepository {
  private final DataSource source;

  public JdbcNoteRepository(DataSource source) {
    this.source = source;
  }

  @Override
  public long save(Note note) {
    try (var connection = source.getConnection();
        var statement =
            connection.prepareStatement(
                "INSERT INTO notes (id, owner, title, text, created_at) VALUES (?, ?, ?, ?, ?)")) {
      statement.setLong(1, note.id());
      statement.setString(2, note.owner());
      statement.setString(3, note.title());
      statement.setString(4, note.text());
      statement.setTimestamp(5, Timestamp.from(note.createdAt()));
      statement.executeUpdate();
      return note.id();
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not store the note", failure);
    }
  }

  @Override
  public Optional<Note> findById(long id) {
    try (var connection = source.getConnection();
        var statement = connection.prepareStatement("SELECT * FROM notes WHERE id = ?")) {
      statement.setLong(1, id);
      try (var result = statement.executeQuery()) {
        return result.next() ? Optional.of(read(result)) : Optional.empty();
      }
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not read the note", failure);
    }
  }

  @Override
  public List<Note> findByOwner(String owner) {
    var all = new ArrayList<Note>();
    try (var connection = source.getConnection();
        var statement =
            connection.prepareStatement("SELECT * FROM notes WHERE owner = ? ORDER BY id")) {
      statement.setString(1, owner);
      try (var result = statement.executeQuery()) {
        while (result.next()) {
          all.add(read(result));
        }
      }
      return List.copyOf(all);
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not list notes", failure);
    }
  }

  @Override
  public boolean update(Note note) {
    try (var connection = source.getConnection();
        var statement =
            connection.prepareStatement(
                "UPDATE notes SET title = ?, text = ? WHERE id = ? AND owner = ?")) {
      statement.setString(1, note.title());
      statement.setString(2, note.text());
      statement.setLong(3, note.id());
      statement.setString(4, note.owner());
      return statement.executeUpdate() == 1;
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not update the note", failure);
    }
  }

  @Override
  public boolean delete(long id, String owner) {
    try (var connection = source.getConnection();
        var statement =
            connection.prepareStatement("DELETE FROM notes WHERE id = ? AND owner = ?")) {
      statement.setLong(1, id);
      statement.setString(2, owner);
      return statement.executeUpdate() == 1;
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not delete the note", failure);
    }
  }

  private static Note read(ResultSet result) throws SQLException {
    Timestamp created = result.getTimestamp("created_at");
    Instant createdAt = created == null ? null : created.toInstant();
    return Note.builder()
        .id(result.getLong("id"))
        .owner(result.getString("owner"))
        .title(result.getString("title"))
        .text(result.getString("text"))
        .createdAt(createdAt)
        .build();
  }
}
