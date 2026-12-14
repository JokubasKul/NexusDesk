package nexusDesk.testing.database;

import nexusDesk.database.ProjectDatabase;
import nexusDesk.database.SubtaskDatabase;
import nexusDesk.database.TaskDatabase;
import nexusDesk.models.Project;
import nexusDesk.models.Task;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TaskDatabaseTest extends DatabaseTestSetup{

    private final SubtaskDatabase subtaskDatabase = new SubtaskDatabase();
    private final TaskDatabase taskDatabase = new TaskDatabase();
    private final ProjectDatabase projectDatabase = new ProjectDatabase();

    private int createTestProject() throws SQLException {

        projectDatabase.createProject("Test project");

        List<Project> projects = projectDatabase.getAllProjects();

        return projects.get(0).getProjectId();
    }

    @Test
    void testCreateTask() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Test task");

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertEquals(1, tasks.size());
        assertEquals("Test task", tasks.get(0).getName());
        assertEquals(projectId, tasks.get(0).getProjectId());
        assertEquals(0, tasks.get(0).getIsComplete());
    }

    @Test
    void testGetAllProjectTasks() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Test task 1");
        taskDatabase.createTask(projectId, "Test task 2");

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertEquals(2, tasks.size());
        assertEquals("Test task 1", tasks.get(0).getName());
        assertEquals("Test task 2", tasks.get(1).getName());
    }

    @Test
    void testUpdateTaskName() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Old task name");

        taskDatabase.updateTaskName(taskDatabase.getAllProjectTasks(projectId).get(0).getTaskId(), "New task name");

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertEquals("New task name", tasks.get(0).getName());
    }

    @Test
    void testUpdateTaskCompletion() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Test task");

        taskDatabase.updateTaskCompletion(taskDatabase.getAllProjectTasks(projectId).get(0).getTaskId());

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertTrue(tasks.isEmpty());
    }

    @Test
    void testUpdateTaskComment() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Test task");

        taskDatabase.updateTaskComment(taskDatabase.getAllProjectTasks(projectId).get(0).getTaskId(), "Updated comment");

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertEquals("Updated comment", tasks.get(0).getComment());
    }

    @Test
    void testDeleteTask() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Test task");

        taskDatabase.deleteTask(taskDatabase.getAllProjectTasks(projectId).get(0).getTaskId());

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertTrue(tasks.isEmpty());
    }

    @Test
    void testDeleteTaskCascadesToSubtasks() throws SQLException {

        int projectId = createTestProject();

        taskDatabase.createTask(projectId, "Test Task");

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        assertFalse(tasks.isEmpty(), "Task was not created!");


        subtaskDatabase.createSubtask(tasks.get(0).getTaskId(), "Test Subtask");

        taskDatabase.deleteTask(tasks.get(0).getTaskId());

        assertTrue(subtaskDatabase.getAllSubtasks(tasks.get(0).getTaskId()).isEmpty());
    }

    @Test
    void testCreateTaskWithInvalidProjectId() {

        assertThrows(SQLException.class, () -> {
            taskDatabase.createTask(99999, "Invalid Task");
        });
    }

}
