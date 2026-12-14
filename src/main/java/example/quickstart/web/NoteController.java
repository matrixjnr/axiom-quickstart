package example.quickstart.web;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.context.Middleware;
import com.jsgalactic.axiom.routing.RouteDoc;
import example.quickstart.dto.NewNoteRequest;
import example.quickstart.dto.NoteResponse;
import example.quickstart.security.JwtSecurity;
import example.quickstart.service.NoteService;

/** HTTP layer for notes: parse, delegate, serialize. No business rules here. */
public final class NoteController {
  private final Application app;
  private final NoteService service;
  private final JwtSecurity security;

  public NoteController(Application app, NoteService service, JwtSecurity security) {
    this.app = app;
    this.service = service;
    this.security = security;
  }

  public void register() {
    Middleware authenticated = security.authenticated();

    var list =
        app.get("/notes", ctx -> ctx.json(service.list(ctx.identity().orElseThrow().principal())),
            authenticated);
    app.describe(
        list,
        RouteDoc.summary("List your notes")
            .tags("notes")
            .operationId("listNotes")
            .response(200, "Your notes", RouteDoc.listOf(NoteResponse.class)));

    var read =
        app.get(
            "/notes/:id",
            ctx ->
                ctx.json(
                    service.find(
                        ctx.identity().orElseThrow().principal(), ctx.pathLong("id"))),
            authenticated);
    app.describe(
        read,
        RouteDoc.summary("Read a note")
            .tags("notes")
            .operationId("readNote")
            .pathParam("id", long.class, "Note id")
            .response(200, "The note", NoteResponse.class)
            .response(404, "No such note"));

    var create =
        app.post(
            "/notes",
            ctx ->
                ctx.status(201)
                    .json(
                        service.create(
                            ctx.identity().orElseThrow().principal(),
                            ctx.validatedBody(NewNoteRequest.class, NoteService.NEW_NOTE))),
            authenticated);
    app.describe(
        create,
        RouteDoc.summary("Create a note")
            .tags("notes")
            .operationId("createNote")
            .requestBody(NewNoteRequest.class)
            .response(201, "The stored note", NoteResponse.class)
            .response(422, "The note is not valid"));

    var update =
        app.put(
            "/notes/:id",
            ctx ->
                ctx.json(
                    service.update(
                        ctx.identity().orElseThrow().principal(),
                        ctx.pathLong("id"),
                        ctx.validatedBody(NewNoteRequest.class, NoteService.NEW_NOTE))),
            authenticated);
    app.describe(
        update,
        RouteDoc.summary("Replace a note")
            .tags("notes")
            .operationId("updateNote")
            .pathParam("id", long.class, "Note id")
            .requestBody(NewNoteRequest.class)
            .response(200, "The stored note", NoteResponse.class)
            .response(404, "No such note"));

    var delete =
        app.delete(
            "/notes/:id",
            ctx -> {
              service.delete(ctx.identity().orElseThrow().principal(), ctx.pathLong("id"));
              return ctx.noContent();
            },
            authenticated);
    app.describe(
        delete,
        RouteDoc.summary("Delete a note")
            .tags("notes")
            .operationId("deleteNote")
            .pathParam("id", long.class, "Note id")
            .response(204, "Deleted")
            .response(404, "No such note"));

    var admin =
        app.get(
            "/admin/notes/:owner",
            ctx -> ctx.json(service.list(ctx.pathDecoded("owner"))),
            security.hasRole("admin"));
    app.describe(
        admin,
        RouteDoc.summary("List any owner's notes")
            .tags("admin")
            .operationId("listOwnerNotes")
            .pathParam("owner", String.class, "Owner")
            .response(200, "The owner's notes", RouteDoc.listOf(NoteResponse.class)));
  }
}
