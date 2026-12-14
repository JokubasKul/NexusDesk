package nexusDesk.testing.controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import nexusDesk.controllers.NoteController;
import nexusDesk.database.NoteDatabase;
import nexusDesk.models.Note;
import nexusDesk.testing.database.DatabaseTestSetup;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteControllerTest extends DatabaseTestSetup {

    private final NoteDatabase noteDatabase = new NoteDatabase();

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    private <T> T runOnFXThread(java.util.concurrent.Callable<T> action)
            throws Exception {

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

        assertTrue(latch.await(10, TimeUnit.SECONDS));

        if (error.get() != null) {
            throw new RuntimeException(error.get());
        }

        return result.get();
    }

    private NoteController loadNoteView(Note note) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NoteView.fxml"));

        loader.load();

        NoteController controller = loader.getController();
        controller.setNote(note);

        return controller;
    }

    @Test
    void testLoadNoteDetails() throws Exception {

        noteDatabase.createNote("Test note");

        Note note = noteDatabase.getAllNotes().get(0);

        String content = "This is the note content.";
        noteDatabase.updateNoteContent(note.getNoteId(), content);

        note = noteDatabase.getAllNotes().get(0);

        Note finalNote = note;

        runOnFXThread(() -> {
            NoteController controller = loadNoteView(finalNote);

            assertEquals("Test note",
                    controller.getNoteTitle().getText());

            assertEquals(content,
                    controller.getNoteContent().getText());

            return null;
        });
    }

    @Test
    void testAutoSaveNoteContent() throws Exception {

        noteDatabase.createNote("Autosave test");

        Note note = noteDatabase.getAllNotes().get(0);

        String updatedContent = "Updated note content.";

        runOnFXThread(() -> {
            NoteController controller = loadNoteView(note);

            controller.getNoteContent().setText(updatedContent);

            return null;
        });

        // Wait for the 500ms PauseTransition to save the content.
        Thread.sleep(800);

        Note savedNote = noteDatabase.getAllNotes().get(0);

        assertEquals(updatedContent, savedNote.getContent());
    }

    @Test
    void testEditNoteTitle() throws Exception {

        noteDatabase.createNote("Old title");

        Note note = noteDatabase.getAllNotes().get(0);

        runOnFXThread(() -> {

            NoteController controller = loadNoteView(note);

            controller.setMainContent(new StackPane());

            controller.getEditTitleButton().fire();

            HBox titleBox = controller.getTitleBox();

            TextField titleField = (TextField) titleBox.getChildren()
                    .stream()
                    .filter(node -> node instanceof TextField)
                    .findFirst()
                    .orElseThrow();

            titleField.setText("New title");
            titleField.fireEvent(new ActionEvent());

            return null;
        });

        Note savedNote = noteDatabase.getAllNotes().get(0);

        assertEquals("New title", savedNote.getTitle());
    }
}
