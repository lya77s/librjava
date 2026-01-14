package kz.practice.library;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class LibraryService {

    public static final int MAX_BORROWED_PER_STUDENT = 3;
    public static final int LOAN_DAYS = 14;

    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final Map<String, Loan> activeLoansByIsbn = new HashMap<>();
    private final Map<String, Integer> borrowedCountByStudentId = new HashMap<>();

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book cannot be null");
        booksByIsbn.put(book.getIsbn(), book);
    }

    public LocalDate lendBook(String isbn, Student student, LocalDate lendDate) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN cannot be empty");
        if (student == null) throw new IllegalArgumentException("Student cannot be null");
        if (lendDate == null) throw new IllegalArgumentException("Lend date cannot be null");

        Book book = booksByIsbn.get(isbn);
        if (book == null) throw new NoSuchElementException("Book not found");

        if (!book.isAvailable() || activeLoansByIsbn.containsKey(isbn)) {
            throw new IllegalStateException("Book is not available");
        }

        int borrowed = borrowedCountByStudentId.getOrDefault(student.getId(), 0);
        if (borrowed >= MAX_BORROWED_PER_STUDENT) {
            throw new IllegalStateException("Student reached borrow limit");
        }

        LocalDate dueDate = lendDate.plusDays(LOAN_DAYS);
        activeLoansByIsbn.put(isbn, new Loan(isbn, student.getId(), dueDate));
        borrowedCountByStudentId.put(student.getId(), borrowed + 1);
        book.setAvailable(false);

        return dueDate;
    }

    public void returnBook(String isbn, LocalDate returnDate) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN cannot be empty");
        if (returnDate == null) throw new IllegalArgumentException("Return date cannot be null");

        Loan loan = activeLoansByIsbn.get(isbn);
        if (loan == null) throw new IllegalStateException("This book is not currently loaned");

        Book book = booksByIsbn.get(isbn);
        if (book == null) throw new NoSuchElementException("Book not found");

        activeLoansByIsbn.remove(isbn);

        int current = borrowedCountByStudentId.getOrDefault(loan.studentId, 0);
        borrowedCountByStudentId.put(loan.studentId, Math.max(0, current - 1));

        book.setAvailable(true);
    }

    public boolean isBookAvailable(String isbn) {
        Book book = booksByIsbn.get(isbn);
        if (book == null) throw new NoSuchElementException("Book not found");
        return book.isAvailable();
    }

    public LocalDate getDueDate(String isbn) {
        Loan loan = activeLoansByIsbn.get(isbn);
        if (loan == null) throw new IllegalStateException("No active loan for this book");
        return loan.dueDate;
    }

    public int getBorrowedCount(Student student) {
        if (student == null) throw new IllegalArgumentException("Student cannot be null");
        return borrowedCountByStudentId.getOrDefault(student.getId(), 0);
    }

    private static class Loan {
        private final String studentId;
        private final LocalDate dueDate;

        private Loan(String isbn, String studentId, LocalDate dueDate) {
            this.studentId = studentId;
            this.dueDate = dueDate;
        }
    }
}
