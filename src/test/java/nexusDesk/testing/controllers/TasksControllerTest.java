package nexusDesk.testing.controllers;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import nexusDesk.controllers.TasksController;
import nexusDesk.database.ProjectDatabase;
import nexusDesk.database.SubtaskDatabase;
import nexusDesk.database.TaskDatabase;
import nexusDesk.models.Task;
import nexusDesk.testing.database.DatabaseTestSetup;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class TasksControllerTest extends DatabaseTestSetup {

    private final ProjectDatabase projectDatabase = new ProjectDatabase();
    private final TaskDatabase taskDatabase = new TaskDatabase();
    private final SubtaskDatabase subtaskDatabase = new SubtaskDatabase();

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
        TasksController controller;
        BorderPane root;

        LoadedView(TasksController controller, BorderPane root) {
            this.controller = controller;
            this.root = root;
        }
    }

    private LoadedView loadTasksView() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/TasksView.fxml")
        );

        BorderPane root = loader.load();

        TasksController controller = loader.getController();

        new Scene(root);

        int projectId = projectDatabase.getAllProjects()
                .get(0).getProjectId();

        controller.setProject(projectId, 26, "Test Project");

        return new LoadedView(controller, root);
    }

    @Test
    void testLoadTasks() throws Exception {
        projectDatabase.createProject("Test Project");

        int projectId = projectDatabase.getAllProjects().get(0).getProjectId();

        taskDatabase.createTask(projectId, "Task A");
        taskDatabase.createTask(projectId, "Task B");

        runOnFXThread(() -> {
            LoadedView view = loadTasksView();

            assertEquals(2, view.controller.getTasksList()
                    .getChildren().size());

            return null;
        });
    }

    @Test
    void testDisplayTaskName() throws Exception {
        projectDatabase.createProject("Test Project");

        int projectId = projectDatabase.getAllProjects()
                .get(0).getProjectId();

        taskDatabase.createTask(projectId, "My Task");

        runOnFXThread(() -> {
            LoadedView view = loadTasksView();

            HBox card = (HBox) view.controller.getTasksList()
                    .getChildren().get(0);

            Label taskName = (Label) card.getChildren().get(1);

            assertEquals("My Task", taskName.getText());

            return null;
        });
    }

    @Test
    void testCompleteTask() throws Exception {
        projectDatabase.createProject("Test Project");

        int projectId = projectDatabase.getAllProjects()
                .get(0).getProjectId();

        taskDatabase.createTask(projectId, "Task A");

        runOnFXThread(() -> {
            LoadedView view = loadTasksView();

            VBox tasksList = view.controller.getTasksList();
            HBox card = (HBox) tasksList.getChildren().get(0);

            Button completeButton = (Button) card.getChildren().get(0);

            completeButton.fire();

            assertTrue(tasksList.getChildren().isEmpty());
            assertTrue(taskDatabase.getAllProjectTasks(projectId).isEmpty());

            return null;
        });
    }

    @Test
    void testAddTask() throws Exception {
        projectDatabase.createProject("Test Project");

        runOnFXThread(() -> {
            LoadedView view = loadTasksView();

            Label addTask = (Label) view.root.getScene()
                    .lookup("#addTask");

            addTask.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            TextField textField = (TextField)
                    view.controller.getTasksList().getChildren().get(0);

            textField.setText("New Task");
            textField.fireEvent(new javafx.event.ActionEvent());

            int projectId = projectDatabase.getAllProjects()
                    .get(0).getProjectId();

            assertEquals(1, taskDatabase.getAllProjectTasks(projectId).size());
            assertEquals(
                    "New Task",
                    taskDatabase.getAllProjectTasks(projectId).get(0).getName()
            );

            return null;
        });
    }

    @Test
    void testRejectEmptyTaskName() throws Exception {
        projectDatabase.createProject("Test Project");

        runOnFXThread(() -> {
            LoadedView view = loadTasksView();

            Label addTask = (Label) view.root.getScene()
                    .lookup("#addTask");

            addTask.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            TextField textField = (TextField)
                    view.controller.getTasksList().getChildren().get(0);

            textField.setText("   ");
            textField.fireEvent(new javafx.event.ActionEvent());

            assertTrue(view.controller.getTasksList()
                    .getChildren().isEmpty());

            int projectId = projectDatabase.getAllProjects()
                    .get(0).getProjectId();

            assertTrue(taskDatabase.getAllProjectTasks(projectId).isEmpty());

            return null;
        });
    }

    @Test
    void testDisplayTaskDetails() throws Exception {
        projectDatabase.createProject("Test Project");
        taskDatabase.createTask(projectDatabase.getAllProjects().get(0).getProjectId(), "Test Task");

        LoadedView view = runOnFXThread(this::loadTasksView);

        runOnFXThread(() -> {
            HBox taskCard = (HBox) view.controller.getTasksList()
                    .getChildren().get(0);

            taskCard.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            assertNotNull(view.controller.getTaskDetails().getCenter());

            VBox details = (VBox) view.controller.getTaskDetails().getCenter();
            HBox titleBox = (HBox) details.getChildren().get(0);
            Label taskTitle = (Label) titleBox.getChildren().get(0);

            assertEquals("Test Task", taskTitle.getText());
            return null;
        });
    }

    @Test
    void testAddSubtask() throws Exception {
        projectDatabase.createProject("Test Project");
        taskDatabase.createTask(projectDatabase.getAllProjects().get(0).getProjectId(), "Test Task");

        LoadedView view = runOnFXThread(this::loadTasksView);

        runOnFXThread(() -> {
            HBox taskCard = (HBox) view.controller.getTasksList()
                    .getChildren().get(0);

            taskCard.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            VBox details = (VBox) view.controller.getTaskDetails().getCenter();
            Label addSubtask = (Label) details.getChildren().get(1);

            addSubtask.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            VBox subtasksList = (VBox) details.getChildren().get(2);
            TextField input = (TextField) subtasksList.getChildren().get(0);

            input.setText("Test Subtask");
            input.fireEvent(new javafx.event.ActionEvent());

            return null;
        });
    }

    @Test
    void testEditTaskName() throws Exception {
        projectDatabase.createProject("Test Project");
        taskDatabase.createTask(projectDatabase.getAllProjects().get(0).getProjectId(), "Old Task");

        LoadedView view = runOnFXThread(this::loadTasksView);

        runOnFXThread(() -> {
            HBox taskCard = (HBox) view.controller.getTasksList()
                    .getChildren().get(0);

            Label taskName = (Label) taskCard.getChildren().get(1);

            taskCard.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            VBox details = (VBox) view.controller.getTaskDetails().getCenter();
            HBox titleBox = (HBox) details.getChildren().get(0);
            Button editButton = (Button) titleBox.getChildren().get(1);

            editButton.fire();

            TextField input = (TextField) titleBox.getChildren().get(0);
            input.setText("Updated Task");
            input.fireEvent(new javafx.event.ActionEvent());

            return null;
        });

        assertEquals("Updated Task", taskDatabase.getAllProjectTasks(projectDatabase.getAllProjects().get(0).getProjectId()).get(0).getName());
    }

    @Test
    void testEditSubtaskName() throws Exception {
        projectDatabase.createProject("Test Project");
        taskDatabase.createTask(projectDatabase.getAllProjects().get(0).getProjectId(), "Test Task");

        Task task = taskDatabase.getAllProjectTasks(projectDatabase.getAllProjects().get(0).getProjectId()).get(0);
        subtaskDatabase.createSubtask(task.getTaskId(), "Old Subtask");

        LoadedView view = runOnFXThread(this::loadTasksView);

        runOnFXThread(() -> {
            HBox taskCard = (HBox) view.controller.getTasksList()
                    .getChildren().get(0);

            taskCard.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            VBox details = (VBox) view.controller.getTaskDetails().getCenter();
            VBox subtasksList = (VBox) details.getChildren().get(2);

            HBox subtaskCard = (HBox) subtasksList.getChildren().get(0);
            Button editButton = (Button) subtaskCard.getChildren().get(4);

            editButton.fire();

            TextField input = (TextField) subtaskCard.getChildren().get(2);
            input.setText("Updated Subtask");
            input.fireEvent(new javafx.event.ActionEvent());

            return null;
        });
    }

    @Test
    void testSaveComment() throws Exception {
        projectDatabase.createProject("Test Project");
        taskDatabase.createTask(projectDatabase.getAllProjects().get(0).getProjectId(), "Test Task");

        LoadedView view = runOnFXThread(this::loadTasksView);

        runOnFXThread(() -> {
            HBox taskCard = (HBox) view.controller.getTasksList()
                    .getChildren().get(0);

            Button commentButton = (Button) taskCard.getChildren().get(4);
            commentButton.fireEvent(new MouseEvent(
                    MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0,
                    MouseButton.PRIMARY,
                    1,
                    false, false, false, false,
                    true, false, false,
                    true, false, false, null
            ));

            VBox details = (VBox) view.controller.getTaskDetails().getCenter();
            TextArea commentInput = null;
            Button saveButton = null;

            for (javafx.scene.Node node : details.getChildren()) {
                if (node instanceof TextArea textArea) {
                    commentInput = textArea;
                } else if (node instanceof HBox buttons) {
                    for (javafx.scene.Node child : buttons.getChildren()) {
                        if (child instanceof Button button
                                && button.getText().equals("Save")) {
                            saveButton = button;
                        }
                    }
                }
            }

            assertNotNull(commentInput);
            assertNotNull(saveButton);

            commentInput.setText("This is a test comment.");
            saveButton.fire();

            return null;
        });

        assertEquals("This is a test comment.", taskDatabase.getAllProjectTasks(projectDatabase.getAllProjects().get(0).getProjectId()).get(0).getComment());
    }
}
