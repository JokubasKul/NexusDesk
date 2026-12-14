package nexusDesk.testing.database;

import nexusDesk.database.NoteDatabase;
import nexusDesk.models.Note;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NoteDatabaseTest extends SubtaskDatabaseTest {

    NoteDatabase noteDatabase = new NoteDatabase();

    @Test
    void testCreateNote() throws SQLException {

        noteDatabase.createNote("Test note");

        List<Note> notes = noteDatabase.getAllNotes();

        assertEquals(1, notes.size());
        assertEquals("Test note", notes.get(0).getTitle());
        assertEquals(26, notes.get(0).getColourId());
        assertNull(notes.get(0).getContent());
    }

    @Test
    void testGetAllNotes() throws SQLException {

        noteDatabase.createNote("Note 1");
        noteDatabase.createNote("Note 2");

        List<Note> notes = noteDatabase.getAllNotes();

        assertEquals(2, notes.size());
        assertEquals("Note 1", notes.get(0).getTitle());
        assertEquals("Note 2", notes.get(1).getTitle());
    }

    @Test
    void testUpdateNoteTitle() throws SQLException {

        noteDatabase.createNote("Old Title");

        noteDatabase.updateNoteTitle(noteDatabase.getAllNotes().get(0).getNoteId(), "New Title");

        List<Note> notes = noteDatabase.getAllNotes();

        assertEquals("New Title", notes.get(0).getTitle());
    }

    @Test
    void testUpdateNoteContent() throws SQLException {

        noteDatabase.createNote("Test note");

        noteDatabase.updateNoteContent(noteDatabase.getAllNotes().get(0).getNoteId(), "New note content.");

        List<Note> notes = noteDatabase.getAllNotes();

        assertEquals("New note content.", notes.get(0).getContent());
    }

    @Test
    void testDeleteNote() throws SQLException {

        noteDatabase.createNote("Test note");

        noteDatabase.deleteNote(noteDatabase.getAllNotes().get(0).getNoteId());

        assertTrue(noteDatabase.getAllNotes().isEmpty());
    }

}
