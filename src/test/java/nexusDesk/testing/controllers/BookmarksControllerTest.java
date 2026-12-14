package nexusDesk.testing.controllers;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import nexusDesk.controllers.BookmarksController;
import nexusDesk.database.BookmarkDatabase;
import nexusDesk.models.Bookmark;
import nexusDesk.testing.database.DatabaseTestSetup;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BookmarksControllerTest extends DatabaseTestSetup {

    private final BookmarkDatabase bookmarkDatabase = new BookmarkDatabase();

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

    private static class LoadedView {
        BookmarksController controller;
        Parent root;

        LoadedView(BookmarksController controller, Parent root) {
            this.controller = controller;
            this.root = root;
        }
    }

    private LoadedView loadBookmarksView() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/BookmarksView.fxml"));

        Parent root = loader.load();

        new Scene(root);

        return new LoadedView(loader.getController(), root);
    }

    private void clickAddBookmark(LoadedView view) {
        Label addLabel = (Label) view.root.lookup("#addBookmark");

        assertNotNull(addLabel);

        addLabel.fireEvent(new MouseEvent(
                MouseEvent.MOUSE_CLICKED,
                0, 0, 0, 0,
                MouseButton.PRIMARY,
                1,
                false, false, false, false,
                true, false, false,
                true, false, false,
                null
        ));
    }

    @Test
    void testLoadBookmarks() throws Exception {
        bookmarkDatabase.createBookmark("Google", "Search engine", 1, "https://google.com");
        bookmarkDatabase.createBookmark("GitHub", "Code hosting", 0, "");

        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            VBox bookmarksList = view.controller.getBookmarksList();

            assertEquals(2, bookmarksList.getChildren().size());

            return null;
        });
    }

    @Test
    void testDisplayBookmarkDetails() throws Exception {
        bookmarkDatabase.createBookmark(
                "Google", "Search engine", 1, "https://google.com"
        );

        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            VBox bookmarksList = view.controller.getBookmarksList();

            VBox card = (VBox) bookmarksList.getChildren().get(0);
            HBox functionality = (HBox) card.getChildren().get(0);

            Label title = (Label) functionality.getChildren().get(0);
            Label description = (Label) card.getChildren().get(1);

            assertEquals("Google", title.getText());
            assertEquals("Search engine", description.getText());

            assertEquals(6, functionality.getChildren().size());

            return null;
        });
    }

    @Test
    void testDisplayDefaultDescription() throws Exception {
        bookmarkDatabase.createBookmark(
                "Example", "", 0, ""
        );

        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            VBox card = (VBox) view.controller.getBookmarksList()
                    .getChildren().get(0);

            Label description = (Label) card.getChildren().get(1);

            assertEquals("No description", description.getText());

            return null;
        });
    }

    @Test
    void testDeleteBookmark() throws Exception {
        bookmarkDatabase.createBookmark(
                "Delete me", "Temporary bookmark", 0, ""
        );

        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            VBox bookmarksList = view.controller.getBookmarksList();
            VBox card = (VBox) bookmarksList.getChildren().get(0);

            HBox functionality = (HBox) card.getChildren().get(0);

            Button deleteButton =
                    (Button) functionality.getChildren().get(4);

            deleteButton.fire();

            assertTrue(bookmarksList.getChildren().isEmpty());
            assertTrue(bookmarkDatabase.getAllBookmarks().isEmpty());

            return null;
        });
    }

    @Test
    void testAddBookmark() throws Exception {
        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            clickAddBookmark(view);

            VBox bookmarksList = view.controller.getBookmarksList();
            VBox addBox = (VBox) bookmarksList.getChildren().get(0);

            TextField titleField = (TextField) addBox.getChildren().get(0);
            TextArea descriptionField =
                    (TextArea) addBox.getChildren().get(1);

            CheckBox needsUrl =
                    (CheckBox) addBox.getChildren().get(2);

            TextField urlField = (TextField) addBox.getChildren().get(3);

            HBox buttons = (HBox) addBox.getChildren().get(4);
            Button saveButton = (Button) buttons.getChildren().get(0);

            titleField.setText("Stack Overflow");
            descriptionField.setText("Programming questions");
            needsUrl.fire();
            urlField.setText("https://stackoverflow.com");

            saveButton.fire();

            assertEquals(1, bookmarkDatabase.getAllBookmarks().size());

            Bookmark saved = bookmarkDatabase.getAllBookmarks().get(0);

            assertEquals("Stack Overflow", saved.getTitle());
            assertEquals("Programming questions", saved.getDescription());
            assertEquals(1, saved.getNeedsUrl());
            assertEquals("https://stackoverflow.com", saved.getUrl());

            return null;
        });
    }

    @Test
    void testRejectEmptyBookmarkTitle() throws Exception {
        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            clickAddBookmark(view);

            VBox bookmarksList = view.controller.getBookmarksList();
            VBox addBox = (VBox) bookmarksList.getChildren().get(0);

            HBox buttons = (HBox) addBox.getChildren().get(4);
            Button saveButton = (Button) buttons.getChildren().get(0);

            saveButton.fire();

            assertTrue(bookmarkDatabase.getAllBookmarks().isEmpty());

            // The form should remain visible.
            assertSame(addBox, bookmarksList.getChildren().get(0));

            return null;
        });
    }

    @Test
    void testEditBookmark() throws Exception {
        bookmarkDatabase.createBookmark(
                "Old title",
                "Old description",
                1,
                "https://old.example"
        );

        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            VBox bookmarksList = view.controller.getBookmarksList();
            VBox card = (VBox) bookmarksList.getChildren().get(0);

            HBox functionality = (HBox) card.getChildren().get(0);

            Button editButton =
                    (Button) functionality.getChildren().get(4);

            editButton.fire();

            VBox editBox = (VBox) bookmarksList.getChildren().get(0);

            TextField titleField =
                    (TextField) editBox.getChildren().get(0);

            TextArea descriptionField =
                    (TextArea) editBox.getChildren().get(1);

            TextField urlField =
                    (TextField) editBox.getChildren().get(3);

            HBox buttons = (HBox) editBox.getChildren().get(4);
            Button saveButton = (Button) buttons.getChildren().get(0);

            titleField.setText("New title");
            descriptionField.setText("New description");
            urlField.setText("https://example.com");

            saveButton.fire();

            Bookmark saved = bookmarkDatabase.getAllBookmarks().get(0);

            assertEquals("New title", saved.getTitle());
            assertEquals("New description", saved.getDescription());
            assertEquals(1, saved.getNeedsUrl());
            assertEquals("https://example.com", saved.getUrl());

            return null;
        });
    }

    @Test
    void testCancelBookmarkEdit() throws Exception {
        bookmarkDatabase.createBookmark(
                "Original title", "Original description", 0, ""
        );

        runOnFXThread(() -> {
            LoadedView view = loadBookmarksView();

            VBox bookmarksList = view.controller.getBookmarksList();
            VBox originalCard = (VBox) bookmarksList.getChildren().get(0);

            HBox functionality = (HBox) originalCard.getChildren().get(0);

            Button editButton =
                    (Button) functionality.getChildren().get(3);

            editButton.fire();

            VBox editBox = (VBox) bookmarksList.getChildren().get(0);
            HBox buttons = (HBox) editBox.getChildren().get(4);

            Button cancelButton = (Button) buttons.getChildren().get(1);

            cancelButton.fire();

            assertSame(originalCard, bookmarksList.getChildren().get(0));

            Bookmark saved = bookmarkDatabase.getAllBookmarks().get(0);

            assertEquals("Original title", saved.getTitle());
            assertEquals("Original description", saved.getDescription());

            return null;
        });
    }
}
