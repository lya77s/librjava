package kz.practice.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {

    private LibraryService library;
    private Student s1;

    @BeforeEach
    void setUp() {
        library = new LibraryService();
        s1 = new Student("S-001", "Aruzhan");

        library.addBook(new Book("ISBN-1", "Clean Code"));
        library.addBook(new Book("ISBN-2", "Effective Java"));
        library.addBook(new Book("ISBN-3", "JUnit in Action"));
        library.addBook(new Book("ISBN-4", "Design Patterns"));
    }

    @Test
    void lendBook_success_dueDateCalculatedCorrectly() {
        LocalDate lendDate = LocalDate.of(2026, 1, 14);
        LocalDate due = library.lendBook("ISBN-1", s1, lendDate);

        assertEquals(LocalDate.of(2026, 1, 28), due);
        assertFalse(library.isBookAvailable("ISBN-1"));
        assertEquals(1, library.getBorrowedCount(s1));
        assertEquals(LocalDate.of(2026, 1, 28), library.getDueDate("ISBN-1"));
    }

    @Test
    void lendBook_bookNotFound_shouldThrow() {
        LocalDate lendDate = LocalDate.of(2026, 1, 14);

        assertThrows(NoSuchElementException.class,
                () -> library.lendBook("NO-ISBN", s1, lendDate));
    }

    @Test
    void lendBook_studentLimitExceeded_shouldThrow() {
        LocalDate d = LocalDate.of(2026, 1, 14);

        library.lendBook("ISBN-1", s1, d);
        library.lendBook("ISBN-2", s1, d);
        library.lendBook("ISBN-3", s1, d);

        assertEquals(3, library.getBorrowedCount(s1));

        assertThrows(IllegalStateException.class,
                () -> library.lendBook("ISBN-4", s1, d));
    }

    @Test
    void lendBook_notAvailableAlreadyLoaned_shouldThrow() {
        LocalDate d = LocalDate.of(2026, 1, 14);
        library.lendBook("ISBN-1", s1, d);

        assertThrows(IllegalStateException.class,
                () -> library.lendBook("ISBN-1", s1, d));
    }

    @Test
    void returnBook_success_makesBookAvailableAndDecreasesCount() {
        LocalDate d = LocalDate.of(2026, 1, 14);
        library.lendBook("ISBN-2", s1, d);

        library.returnBook("ISBN-2", LocalDate.of(2026, 1, 20));

        assertTrue(library.isBookAvailable("ISBN-2"));
        assertEquals(0, library.getBorrowedCount(s1));
        assertThrows(IllegalStateException.class, () -> library.getDueDate("ISBN-2"));
    }

    @Test
    void returnBook_notLoaned_shouldThrow() {
        assertThrows(IllegalStateException.class,
                () -> library.returnBook("ISBN-3", LocalDate.of(2026, 1, 20)));
    }
}
