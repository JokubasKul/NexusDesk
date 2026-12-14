package nexusDesk.testing.database;

import nexusDesk.database.ProjectDatabase;
import nexusDesk.database.TaskDatabase;
import nexusDesk.models.Project;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectDatabaseTest extends DatabaseTestSetup {

    private final ProjectDatabase projectDatabase = new ProjectDatabase();
    private final TaskDatabase taskDatabase = new TaskDatabase();

    @Test
    void testCreateProject() throws SQLException {

        projectDatabase.createProject("Test project");

        List<Project> projects = projectDatabase.getAllProjects();

        assertEquals(1, projects.size());
        assertEquals("Test project", projects.get(0).getTitle());
        assertEquals(26, projects.get(0).getColourId());
    }

    @Test
    void testGetAllProjects() throws SQLException {

        projectDatabase.createProject("Test project 1");
        projectDatabase.createProject("Test project 2");

        List<Project> projects = projectDatabase.getAllProjects();

        assertEquals(2, projects.size());
        assertEquals("Test project 1", projects.get(0).getTitle());
        assertEquals("Test project 2", projects.get(1).getTitle());
    }

    @Test
    void testUpdateProjectTitle() throws SQLException {

        projectDatabase.createProject("Old project title");

        int projectId = projectDatabase.getAllProjects().get(0).getProjectId();

        projectDatabase.updateProjectTitle(projectId, "New project title");

        List<Project> projects = projectDatabase.getAllProjects();

        assertEquals("New project title", projects.get(0).getTitle());
    }

    @Test
    void testDeleteProject() throws SQLException {

        projectDatabase.createProject("Project");

        projectDatabase.deleteProject(projectDatabase.getAllProjects().get(0).getProjectId());

        assertTrue(projectDatabase.getAllProjects().isEmpty());
    }

    @Test
    void testDeleteProjectCascadesToTasks() throws SQLException {

        projectDatabase.createProject("Test Project");

        List<Project> projects = projectDatabase.getAllProjects();

        assertFalse(projects.isEmpty(), "Project was not created!");

        taskDatabase.createTask(projects.get(0).getProjectId(), "Test Task");

        projectDatabase.deleteProject(projects.get(0).getProjectId());

        assertTrue(taskDatabase.getAllProjectTasks(projects.get(0).getProjectId()).isEmpty());
    }

}
