package nexusDesk.testing.controllers;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import nexusDesk.controllers.MainController;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MainControllerTest {

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
    }

    private <T> T runOnFXThread(
            java.util.concurrent.Callable<T> action
    ) throws Exception {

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
        MainController controller;
        BorderPane root;

        LoadedView(MainController controller, BorderPane root) {
            this.controller = controller;
            this.root = root;
        }
    }

    private LoadedView loadMainView() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));

        BorderPane root = loader.load();
        MainController controller = loader.getController();

        new Scene(root);

        return new LoadedView(controller, root);
    }

    @Test
    void testLoadMainView() throws Exception {
        LoadedView view = runOnFXThread(this::loadMainView);

        assertNotNull(view.controller);
        assertNotNull(view.controller.getMainContent());
        assertTrue(view.controller.getMainContent().getChildren().isEmpty());
    }

    @Test
    void testOpenProjects() throws Exception {
        LoadedView view = runOnFXThread(this::loadMainView);

        runOnFXThread(() -> {
            view.controller.openProjects();
            return null;
        });

        assertEquals(1, view.controller.getMainContent().getChildren().size());
    }

    @Test
    void testOpenTasks() throws Exception {
        LoadedView view = runOnFXThread(this::loadMainView);

        runOnFXThread(() -> {
            view.controller.openTasks();
            return null;
        });

        assertEquals(1, view.controller.getMainContent().getChildren().size());
    }

    @Test
    void testOpenNotes() throws Exception {
        LoadedView view = runOnFXThread(this::loadMainView);

        runOnFXThread(() -> {
            view.controller.openNotes();
            return null;
        });

        assertEquals(1, view.controller.getMainContent().getChildren().size());
    }

    @Test
    void testOpenBookmarks() throws Exception {
        LoadedView view = runOnFXThread(this::loadMainView);

        runOnFXThread(() -> {
            view.controller.openBookmarks();
            return null;
        });

        assertEquals(1, view.controller.getMainContent().getChildren().size());
    }

    @Test
    void testOpenConverters() throws Exception {
        LoadedView view = runOnFXThread(this::loadMainView);

        runOnFXThread(() -> {
            view.controller.openConverters();
            return null;
        });

        assertEquals(1, view.controller.getMainContent().getChildren().size());
    }
}

