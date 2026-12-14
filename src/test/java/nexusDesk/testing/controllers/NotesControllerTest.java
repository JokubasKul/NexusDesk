package nexusDesk.testing.controllers;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import nexusDesk.controllers.NotesController;
import nexusDesk.database.NoteDatabase;
import nexusDesk.testing.database.DatabaseTestSetup;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class NotesControllerTest extends DatabaseTestSetup {

    private final NoteDatabase noteDatabase = new NoteDatabase();

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS),
                "JavaFX failed to initialize");
    }

    private <T> T runOnFXThread(java.util.concurrent.Callable<T> action) throws Exception {

        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                result.set(action.call());
            } catch (Throwable e) {
                error.set(e);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(10, TimeUnit.SECONDS), "JavaFX operation timed out");

        if (error.get() != null) {
            throw new RuntimeException(error.get());
        }

        return result.get();
    }

    private NotesController loadNotesView() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NotesView.fxml"));

        loader.load();

        return loader.getController();
    }

    @Test
    void testLoadNotes() throws Exception {
        noteDatabase.createNote("First note");
        noteDatabase.createNote("Second note");

        runOnFXThread(() -> {
            NotesController controller = loadNotesView();

            VBox notesList = controller.getNotesList();

            assertNotNull(notesList);
            assertEquals(2, notesList.getChildren().size());

            return null;
        });
    }

    @Test
    void testDisplayNotePreview() throws Exception {
        noteDatabase.createNote("Long note");

        String content = "A".repeat(150);

        noteDatabase.updateNoteContent(1, content);

        runOnFXThread(() -> {
            NotesController controller = loadNotesView();

            VBox notesList = controller.getNotesList();

            VBox noteCard = (VBox) notesList.getChildren().get(0);

            Label preview =
                    (Label) noteCard.getChildren().get(1);

            assertEquals(103, preview.getText().length());
            assertEquals("A".repeat(100) + "...", preview.getText());

            return null;
        });
    }

    @Test
    void testDeleteNote() throws Exception {
        noteDatabase.createNote("Note to delete");

        runOnFXThread(() -> {
            NotesController controller = loadNotesView();

            VBox notesList = controller.getNotesList();

            VBox noteCard = (VBox) notesList.getChildren().get(0);

            HBox functionality =
                    (HBox) noteCard.getChildren().get(0);

            Button deleteButton =
                    (Button) functionality.getChildren().get(3);

            deleteButton.fire();

            assertTrue(noteDatabase.getAllNotes().isEmpty());
            assertTrue(notesList.getChildren().isEmpty());

            return null;
        });
    }
}


