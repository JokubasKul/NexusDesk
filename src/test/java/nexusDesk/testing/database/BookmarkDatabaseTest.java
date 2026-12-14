package nexusDesk.testing.database;

import nexusDesk.database.BookmarkDatabase;
import nexusDesk.models.Bookmark;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BookmarkDatabaseTest extends DatabaseTestSetup {

    BookmarkDatabase bookmarkDatabase = new BookmarkDatabase();

    @Test
    void testCreateBookmark() throws SQLException {

        bookmarkDatabase.createBookmark(
                "Google",
                "Search engine",
                1,
                "https://google.com"
        );

        List<Bookmark> bookmarks = bookmarkDatabase.getAllBookmarks();

        assertEquals(1, bookmarks.size());
        assertEquals("Google", bookmarks.get(0).getTitle());
        assertEquals("Search engine", bookmarks.get(0).getDescription());
        assertEquals(1, bookmarks.get(0).getNeedsUrl());
        assertEquals("https://google.com", bookmarks.get(0).getUrl());
        assertEquals(26, bookmarks.get(0).getColourId());
    }

    @Test
    void testGetAllBookmarks() throws SQLException {

        bookmarkDatabase.createBookmark("Google", "Search", 1, "https://google.com");
        bookmarkDatabase.createBookmark("GitHub", "Code hosting", 1, "https://github.com");

        List<Bookmark> bookmarks = bookmarkDatabase.getAllBookmarks();

        assertEquals(2, bookmarks.size());
        assertEquals("Google", bookmarks.get(0).getTitle());
        assertEquals("GitHub", bookmarks.get(1).getTitle());
    }

    @Test
    void testUpdateBookmarkTitle() throws SQLException {

        bookmarkDatabase.createBookmark("Old Title", "Description", 1, "https://example.com");

        bookmarkDatabase.updateBookmarkTitle(bookmarkDatabase.getAllBookmarks().get(0).getBookmarkId(), "New Title");

        List<Bookmark> bookmarks = bookmarkDatabase.getAllBookmarks();

        assertEquals("New Title", bookmarks.get(0).getTitle());
    }

    @Test
    void testUpdateBookmarkDescription() throws SQLException {

        bookmarkDatabase.createBookmark("Test bookmark", "Old Description", 1, "https://example.com");

        bookmarkDatabase.updateBookmarkDescription(
                bookmarkDatabase.getAllBookmarks().get(0).getBookmarkId(),
                "New Description"
        );

        List<Bookmark> bookmarks = bookmarkDatabase.getAllBookmarks();

        assertEquals("New Description", bookmarks.get(0).getDescription());
    }

    @Test
    void testUpdateBookmarkUrlWhenNeedsUrlIsZero() throws SQLException {

        bookmarkDatabase.createBookmark("Test bookmark", "Description", 1, "https://old.com");

        bookmarkDatabase.updateBookmarkUrl(
                bookmarkDatabase.getAllBookmarks()
                        .get(0).getBookmarkId(),
                0,
                "https://new.com"
        );

        List<Bookmark> bookmarks = bookmarkDatabase.getAllBookmarks();

        assertEquals(0, bookmarks.get(0).getNeedsUrl());
        assertEquals("https://new.com", bookmarks.get(0).getUrl());
    }

    @Test
    void testUpdateBookmarkUrlWhenNeedsUrlIsOne() throws SQLException {

        bookmarkDatabase.createBookmark("Test", "Description", 1, "https://old.com");

        bookmarkDatabase.updateBookmarkUrl(
                bookmarkDatabase.getAllBookmarks()
                        .get(0).getBookmarkId(),
                1,
                "https://new.com"
        );

        List<Bookmark> bookmarks = bookmarkDatabase.getAllBookmarks();

        assertEquals(1, bookmarks.get(0).getNeedsUrl());
        assertEquals("https://new.com", bookmarks.get(0).getUrl());
    }

    @Test
    void testDeleteBookmark() throws SQLException {

        bookmarkDatabase.createBookmark("Test", "Description", 1, "https://example.com");

        bookmarkDatabase.deleteBookmark(bookmarkDatabase.getAllBookmarks().get(0).getBookmarkId());

        assertTrue(bookmarkDatabase.getAllBookmarks().isEmpty());
    }
}
