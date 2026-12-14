package nexusDesk.testing.controllers;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import nexusDesk.controllers.ProjectsController;
import nexusDesk.database.ProjectDatabase;
import nexusDesk.models.Project;
import nexusDesk.testing.database.DatabaseTestSetup;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ProjectsControllerTest extends DatabaseTestSetup {

    private final ProjectDatabase projectDatabase = new ProjectDatabase();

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
        ProjectsController controller;
        javafx.scene.layout.BorderPane root;

        LoadedView(ProjectsController controller,
                   javafx.scene.layout.BorderPane root) {
            this.controller = controller;
            this.root = root;
        }
    }

    private LoadedView loadProjectsView() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/ProjectsView.fxml")
        );

        javafx.scene.layout.BorderPane root = loader.load();

        ProjectsController controller = loader.getController();

        new Scene(root);

        return new LoadedView(
                controller,
                root
        );
    }

    @Test
    void testLoadProjects() throws Exception {
        projectDatabase.createProject("Project A");
        projectDatabase.createProject("Project B");

        runOnFXThread(() -> {
            LoadedView view = loadProjectsView();

            assertEquals(2, view.controller.getProjectsList()
                    .getChildren().size());

            return null;
        });
    }

    @Test
    void testDisplayProjectTitle() throws Exception {
        projectDatabase.createProject("My Project");

        runOnFXThread(() -> {
            LoadedView view = loadProjectsView();

            VBox projectsList = view.controller.getProjectsList();
            HBox card = (HBox) projectsList.getChildren().get(0);

            Button projectName = (Button) card.getChildren().get(0);

            assertEquals("My Project", projectName.getText());

            return null;
        });
    }

    @Test
    void testDeleteProject() throws Exception {
        projectDatabase.createProject("Project A");

        runOnFXThread(() -> {
            LoadedView view = loadProjectsView();

            VBox projectsList = view.controller.getProjectsList();
            HBox card = (HBox) projectsList.getChildren().get(0);

            Button deleteButton = (Button) card.getChildren().get(2);
            deleteButton.fire();

            assertTrue(projectsList.getChildren().isEmpty());
            assertTrue(projectDatabase.getAllProjects().isEmpty());

            return null;
        });
    }

    @Test
    void testAddProject() throws Exception {
        runOnFXThread(() -> {
            LoadedView view = loadProjectsView();

            Label addProject = (Label) view.root.getScene()
                    .lookup("#addProject");

            addProject.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            TextField textField =
                    (TextField) view.controller.getProjectsList()
                            .getChildren().get(0);

            textField.setText("New Project");
            textField.fireEvent(new javafx.event.ActionEvent());

            assertEquals(1, projectDatabase.getAllProjects().size());
            assertEquals(
                    "New Project",
                    projectDatabase.getAllProjects().get(0).getTitle()
            );

            return null;
        });
    }

    @Test
    void testRejectEmptyProjectTitle() throws Exception {
        runOnFXThread(() -> {
            LoadedView view = loadProjectsView();

            Label addProject = (Label) view.root.getScene()
                    .lookup("#addProject");

            addProject.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            TextField textField =
                    (TextField) view.controller.getProjectsList()
                            .getChildren().get(0);

            textField.setText("   ");
            textField.fireEvent(new javafx.event.ActionEvent());

            assertTrue(view.controller.getProjectsList()
                    .getChildren().isEmpty());

            assertTrue(projectDatabase.getAllProjects().isEmpty());

            return null;
        });
    }
}
