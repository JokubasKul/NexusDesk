package nexusDesk.testing.database;

import nexusDesk.database.ProjectDatabase;
import nexusDesk.database.SubtaskDatabase;
import nexusDesk.database.TaskDatabase;
import nexusDesk.models.Project;
import nexusDesk.models.Subtask;
import nexusDesk.models.Task;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SubtaskDatabaseTest extends DatabaseTestSetup {

    SubtaskDatabase subtaskDatabase = new SubtaskDatabase();
    TaskDatabase taskDatabase = new TaskDatabase();
    ProjectDatabase projectDatabase = new ProjectDatabase();

    private int createTestTask() throws SQLException {

        projectDatabase.createProject("Test project");

        List<Project> projects = projectDatabase.getAllProjects();

        int projectId = projects.get(0).getProjectId();

        taskDatabase.createTask(projectId, "Test task");

        List<Task> tasks = taskDatabase.getAllProjectTasks(projectId);

        return tasks.get(0).getTaskId();
    }

    @Test
    void testCreateSubtask() throws SQLException {

        int taskId = createTestTask();

        subtaskDatabase.createSubtask(taskId, "Test subtask");

        List<Subtask> subtasks = subtaskDatabase.getAllSubtasks(taskId);

        assertEquals(1, subtasks.size());
        assertEquals("Test subtask", subtasks.get(0).getName());
        assertEquals(taskId, subtasks.get(0).getTaskId());
        assertEquals(0, subtasks.get(0).getIsComplete());
    }

    @Test
    void testGetAllSubtasks() throws SQLException {

        int taskId = createTestTask();

        subtaskDatabase.createSubtask(taskId, "Test subtask 1");
        subtaskDatabase.createSubtask(taskId, "Test subtask 2");

        List<Subtask> subtasks = subtaskDatabase.getAllSubtasks(taskId);

        assertEquals(2, subtasks.size());
        assertEquals("Test subtask 1", subtasks.get(0).getName());
        assertEquals("Test subtask 2", subtasks.get(1).getName());
    }

    @Test
    void testUpdateSubtaskName() throws SQLException {

        int taskId = createTestTask();

        subtaskDatabase.createSubtask(taskId, "Test subtask");

        subtaskDatabase.updateSubtaskName(subtaskDatabase.getAllSubtasks(taskId).get(0).getSubtaskId(), "New subtask name");

        List<Subtask> subtasks = subtaskDatabase.getAllSubtasks(taskId);

        assertEquals("New subtask name", subtasks.get(0).getName());
    }

    @Test
    void testUpdateSubtaskCompletion() throws SQLException {

        int taskId = createTestTask();

        subtaskDatabase.createSubtask(taskId, "Test Subtask");

        int subtaskId = subtaskDatabase.getAllSubtasks(taskId)
                .get(0).getSubtaskId();

        subtaskDatabase.updateSubtaskCompletion(subtaskId);

        assertTrue(subtaskDatabase.getAllSubtasks(taskId).isEmpty());
    }

    @Test
    void testDeleteSubtask() throws SQLException {

        int taskId = createTestTask();

        subtaskDatabase.createSubtask(taskId, "Subtask to Delete");

        int subtaskId = subtaskDatabase.getAllSubtasks(taskId)
                .get(0).getSubtaskId();

        subtaskDatabase.deleteSubtask(subtaskId);

        assertTrue(subtaskDatabase.getAllSubtasks(taskId).isEmpty());
    }

    @Test
    void testCreateSubtaskWithInvalidTaskId() {

        assertThrows(SQLException.class, () -> {
            subtaskDatabase.createSubtask(99999, "Invalid Subtask");
        });
    }

}
