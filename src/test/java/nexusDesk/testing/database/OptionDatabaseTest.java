package nexusDesk.testing.database;

import nexusDesk.database.*;
import nexusDesk.models.*;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OptionDatabaseTest extends DatabaseTestSetup {

    private final OptionDatabase optionDatabase = new OptionDatabase();
    private final ProjectDatabase projectDatabase = new ProjectDatabase();
    private final TaskDatabase taskDatabase = new TaskDatabase();
    private final NoteDatabase noteDatabase = new NoteDatabase();
    private final BookmarkDatabase bookmarkDatabase = new BookmarkDatabase();

    @Test
    void testGetColourHex() throws SQLException {

        assertEquals("#FF0000", optionDatabase.getColourHex(1));
    }

    @Test
    void testGetColourHexForInvalidId() throws SQLException {

        assertEquals("#e2e2e2", optionDatabase.getColourHex(999));
    }

    @Test
    void testGetAllColours() throws SQLException {

        List<Colour> colours = optionDatabase.getAllColours();

        assertEquals(29, colours.size());
        assertEquals("Red", colours.get(0).getColour());
        assertEquals("#FF0000", colours.get(0).getHex());
        assertEquals("White", colours.get(28).getColour());
    }

    @Test
    void testUpdateTaskColour() throws SQLException {

        projectDatabase.createProject("Test Project");

        taskDatabase.createTask(projectDatabase.getAllProjects().get(0).getProjectId(), "Test Task");

        optionDatabase.updateTaskColour(taskDatabase.getAllProjectTasks(projectDatabase.getAllProjects().get(0).getProjectId()).get(0).getTaskId(), 1);

        Task task = taskDatabase.getAllProjectTasks(projectDatabase.getAllProjects().get(0).getProjectId()).get(0);

        assertEquals(1, task.getColourId());
    }

    @Test
    void testUpdateProjectColour() throws SQLException {

        projectDatabase.createProject("Test Project");

        int projectId = projectDatabase.getAllProjects().get(0).getProjectId();

        optionDatabase.updateProjectColour(projectId, 2);

        Project project = projectDatabase.getAllProjects().get(0);

        assertEquals(2, project.getColourId());
    }

    @Test
    void testUpdateNoteColour() throws SQLException {

        noteDatabase.createNote("Test Note");

        int noteId = noteDatabase.getAllNotes().get(0).getNoteId();

        optionDatabase.updateNoteColour(noteId, 3);

        Note note = noteDatabase.getAllNotes().get(0);

        assertEquals(3, note.getColourId());
    }

    @Test
    void testUpdateBookmarkColour() throws SQLException {

        bookmarkDatabase.createBookmark(
                "Test Bookmark",
                "Description",
                1,
                "https://example.com"
        );

        int bookmarkId = bookmarkDatabase.getAllBookmarks().get(0).getBookmarkId();

        optionDatabase.updateBookmarkColour(bookmarkId, 4);

        Bookmark bookmark = bookmarkDatabase.getAllBookmarks().get(0);

        assertEquals(4, bookmark.getColourId());
    }
}
