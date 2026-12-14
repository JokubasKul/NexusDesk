package nexusDesk.testing.database;

import nexusDesk.database.DatabaseConnection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

public abstract class DatabaseTestSetup {

    private static Path testDatabase;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        testDatabase = Files.createTempFile("nexusdesk-test-", ".db");

        System.setProperty(
                "nexusdesk.db.url",
                "jdbc:sqlite:" + testDatabase.toAbsolutePath()
        );

        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE projects (
                    project_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    colour_id INTEGER DEFAULT 26,
                    title TEXT NOT NULL,
                    FOREIGN KEY (colour_id) REFERENCES colours(colour_id)
                )
            """);

            stmt.execute("""
                CREATE TABLE tasks (
                    task_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    project_id INTEGER NOT NULL,
                    colour_id INTEGER DEFAULT 26,
                    name TEXT NOT NULL,
                    comment TEXT,
                    isComplete INTEGER DEFAULT 0,
                    FOREIGN KEY (project_id) REFERENCES projects(project_id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (colour_id) REFERENCES colours(colour_id)
                )
            """);

            stmt.execute("""
                CREATE TABLE subtasks (
                    subtask_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    task_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    isComplete INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY (task_id) REFERENCES tasks(task_id)
                        ON DELETE CASCADE
                )
            """);

            stmt.execute("""
                CREATE TABLE notes (
                    note_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    colour_id INTEGER DEFAULT 26,
                    title TEXT NOT NULL,
                    content TEXT,
                    FOREIGN KEY (colour_id) REFERENCES colours(colour_id)
                )
            """);

            stmt.execute("""
                CREATE TABLE bookmarks (
                    bookmark_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    description TEXT,
                    needsUrl INTEGER NOT NULL DEFAULT 0,
                    url TEXT,
                    colour_id INTEGER DEFAULT 26
                )
            """);

            stmt.execute("""
                CREATE TABLE colours (
                    colour_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    colour TEXT NOT NULL,
                    hex TEXT NOT NULL
                )
            """);

            String[] colours = {
                    "Red", "Dark Red", "Crimson", "Tomato", "Orange",
                    "Dark Orange", "Coral", "Yellow", "Gold", "Khaki",
                    "Green", "Lime", "Forest Green", "Sea Green", "Light Green",
                    "Blue", "Dodger Blue", "Sky Blue", "Steel Blue", "Navy",
                    "Purple", "Violet", "Indigo", "Plum", "Black",
                    "Dark Gray", "Gray", "Light Gray", "White"
            };

            String[] hexCodes = {
                    "#FF0000", "#8B0000", "#DC143C", "#FF6347", "#FFA500",
                    "#FF8C00", "#FF7F50", "#FFFF00", "#FFD700", "#F0E68C",
                    "#008000", "#00FF00", "#228B22", "#2E8B57", "#90EE90",
                    "#0000FF", "#1E90FF", "#87CEEB", "#4682B4", "#000080",
                    "#800080", "#EE82EE", "#4B0082", "#DDA0DD", "#000000",
                    "#444444", "#808080", "#D3D3D3", "#FFFFFF"
            };

            for (int i = 0; i < colours.length; i++) {
                stmt.execute(
                        "INSERT INTO colours (colour_id, colour, hex) " +
                                "VALUES (" + (i + 1) + ", '" + colours[i] + "', '" + hexCodes[i] + "')"
                );
            }
        }
    }

    @BeforeEach
    void clearDatabase() throws Exception {
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DELETE FROM subtasks");
            stmt.execute("DELETE FROM tasks");
            stmt.execute("DELETE FROM projects");
            stmt.execute("DELETE FROM bookmarks");
            stmt.execute("DELETE FROM notes");
        }
    }
}
