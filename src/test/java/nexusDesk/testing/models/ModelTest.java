package nexusDesk.testing.models;

import nexusDesk.models.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelTest {

    @Test
    void testTaskSetters() {
        Task task = new Task(1, 2, 3, "Old", "Old comment", 0);

        task.setTaskId(10);
        task.setProjectId(20);
        task.setColourId(5);
        task.setName("New");
        task.setComment("New comment");
        task.setIsComplete(1);

        assertEquals(10, task.getTaskId());
        assertEquals(20, task.getProjectId());
        assertEquals(5, task.getColourId());
        assertEquals("New", task.getName());
        assertEquals("New comment", task.getComment());
        assertEquals(1, task.getIsComplete());
    }

    @Test
    void testBookmarkSetters() {
        Bookmark bookmark = new Bookmark(1, 2, "Old", "Description", 0, "");

        bookmark.setBookmarkId(10);
        bookmark.setColourId(5);
        bookmark.setTitle("New");
        bookmark.setDescription("New description");
        bookmark.setNeedsUrl(1);
        bookmark.setUrl("https://example.com");

        assertEquals(10, bookmark.getBookmarkId());
        assertEquals(5, bookmark.getColourId());
        assertEquals("New", bookmark.getTitle());
        assertEquals("New description", bookmark.getDescription());
        assertEquals(1, bookmark.getNeedsUrl());
        assertEquals("https://example.com", bookmark.getUrl());
    }

    @Test
    void testColourSetters() {
        Colour colour = new Colour(1, "Red", "#FF0000");

        colour.setColourId(10);
        colour.setColour("Blue");
        colour.setHex("#0000FF");

        assertEquals(10, colour.getColourId());
        assertEquals("Blue", colour.getColour());
        assertEquals("#0000FF", colour.getHex());
    }

    @Test
    void testNoteSetters() {
        Note note = new Note(1, 2, "Old", "Old content");

        note.setNoteId(10);
        note.setColourId(5);
        note.setTitle("New");
        note.setContent("New content");

        assertEquals(10, note.getNoteId());
        assertEquals(5, note.getColourId());
        assertEquals("New", note.getTitle());
        assertEquals("New content", note.getContent());
    }

    @Test
    void testProjectSetters() {
        Project project = new Project(1, 2, "Old");

        project.setProjectId(10);
        project.setColourId(5);
        project.setTitle("New");

        assertEquals(10, project.getProjectId());
        assertEquals(5, project.getColourId());
        assertEquals("New", project.getTitle());
    }

    @Test
    void testSubtaskSetters() {
        Subtask subtask = new Subtask(1, 2, "Old", 0);

        subtask.setSubtaskId(10);
        subtask.setTaskId(20);
        subtask.setName("New");
        subtask.setIsComplete(1);

        assertEquals(10, subtask.getSubtaskId());
        assertEquals(20, subtask.getTaskId());
        assertEquals("New", subtask.getName());
        assertEquals(1, subtask.getIsComplete());
    }
}
