package library.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModelTest {

    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);

    private Author author;
    private Book book;
    private Copy copy;
    private Member student;

    @BeforeEach
    void setUp() {
        author = new Author("First author");
        book = new Book("978-0-00-000001-1", "Software Engineering", 2016, author);
        copy = new Copy("C-001", book);
        student = new StudentMember("M-01", "Student 1", "s1@example.org", "L3");
    }

    @Test
    void bookAndAuthorKnowEachOther() {
        assertTrue(book.getAuthors().contains(author));
        assertTrue(author.getBooks().contains(book));
    }

    @Test
    void bookNeedsAtLeastOneAuthor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("978-0-00-000002-8", "No author", 2020, null));
    }

    @Test
    void newCopyIsAvailableAndKnownByItsBook() {
        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
        assertSame(book, copy.getBook());
        assertTrue(book.getCopies().contains(copy));
        assertEquals(1, book.availableCopies());
    }

    @Test
    void borrowingLinksLoanToMemberAndCopy() {
        Loan loan = student.borrow(copy, DAY);
        assertTrue(student.getLoans().contains(loan));
        assertSame(loan, copy.getCurrentLoan());
        assertSame(student, loan.getMember());
        assertSame(copy, loan.getCopy());
        assertEquals(CopyStatus.BORROWED, copy.getStatus());
        assertFalse(copy.isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
        assertEquals(0, book.availableCopies());
    }

    @Test
    void studentCannotBorrowASixthCopy() {
        for (int i = 1; i <= 5; i++) {
            student.borrow(new Copy("S-" + i, book), DAY);
        }
        Copy sixth = new Copy("S-6", book);
        assertThrows(IllegalStateException.class, () -> student.borrow(sixth, DAY));
        assertEquals(5, student.currentLoanCount());
        assertTrue(sixth.isAvailable());
    }

    @Test
    void teacherCanBorrowTenCopies() {
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "Computer Science");
        for (int i = 1; i <= 10; i++) {
            teacher.borrow(new Copy("T-" + i, book), DAY);
        }
        assertEquals(10, teacher.currentLoanCount());
        Copy eleventh = new Copy("T-11", book);
        assertThrows(IllegalStateException.class, () -> teacher.borrow(eleventh, DAY));
    }

    @Test
    void aCopyCannotBeBorrowedTwice() {
        student.borrow(copy, DAY);
        Member other = new StudentMember("M-02", "Student 2", "s2@example.org", "L3");
        assertThrows(IllegalStateException.class, () -> other.borrow(copy, DAY));
        assertEquals(0, other.getLoans().size());
    }

    @Test
    void closingALoanMakesTheCopyAvailableAndKeepsHistory() {
        Loan loan = student.borrow(copy, DAY);
        loan.close(DAY.plusDays(5));
        assertTrue(copy.isAvailable());
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
        assertNull(copy.getCurrentLoan());
        assertEquals(DAY.plusDays(5), loan.getReturnDate());
        assertEquals(0, student.currentLoanCount());
        assertTrue(student.getLoans().contains(loan));
        assertTrue(copy.getLoans().contains(loan));
    }

    @Test
    void aLoanIsLateFromTheDayAfterItsDueDate() {
        Loan loan = student.borrow(copy, DAY);
        LocalDate due = loan.getDueDate();
        assertFalse(loan.isLate(DAY));
        assertFalse(loan.isLate(due));
        assertTrue(loan.isLate(due.plusDays(1)));
    }

    @Test
    void gettersReturnUnmodifiableCollections() {
        assertThrows(UnsupportedOperationException.class, () -> book.getAuthors().add(new Author("X")));
        assertThrows(UnsupportedOperationException.class, () -> author.getBooks().clear());
        assertThrows(UnsupportedOperationException.class, () -> book.getCopies().clear());
        assertThrows(UnsupportedOperationException.class, () -> book.getReservations().clear());
        assertThrows(UnsupportedOperationException.class, () -> student.getLoans().clear());
        assertThrows(UnsupportedOperationException.class, () -> student.getReservations().clear());
        assertThrows(UnsupportedOperationException.class, () -> copy.getLoans().clear());
    }

    @Test
    void reservationsAreKeptInOrder() {
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "Computer Science");
        assertNull(book.firstReservation());
        Reservation r1 = student.reserve(book, DAY);
        Reservation r2 = teacher.reserve(book, DAY.plusDays(1));
        assertSame(r1, book.firstReservation());
        assertEquals(List.of(r1, r2), book.getReservations());
        assertTrue(student.getReservations().contains(r1));
        assertSame(student, book.firstReservation().getMember());
    }

    @Test
    void firstReservationIsTheOldestNotTheFirstAdded() {
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "Computer Science");
        Reservation late = student.reserve(book, DAY.plusDays(5));   // ajoutée en premier, mais plus récente
        Reservation early = teacher.reserve(book, DAY);              // ajoutée en second, mais plus ancienne
        assertSame(early, book.firstReservation());
        assertEquals(List.of(early, late), book.getReservations());
        assertSame(teacher, book.firstReservation().getMember());
    }

    @Test
    void reservationsWithTheSameDateKeepArrivalOrder() {
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "Computer Science");
        Reservation r1 = student.reserve(book, DAY);
        Reservation r2 = teacher.reserve(book, DAY);
        assertEquals(List.of(r1, r2), book.getReservations());
        assertSame(r1, book.firstReservation());
    }

    @Test
    void reservationKnowsItsBook() {
        Reservation r = student.reserve(book, DAY);
        assertSame(book, r.getBook());
        assertTrue(book.getReservations().contains(r));
        assertSame(r, book.firstReservation());
    }

    @Test
    void onlyAnAvailableCopyCanBeMarkedLost() {
        Copy other = new Copy("C-002", book);
        student.borrow(other, DAY);
        assertThrows(IllegalStateException.class, other::markLost);

        copy.markLost();
        assertEquals(CopyStatus.LOST, copy.getStatus());
        assertFalse(copy.isAvailable());
        assertThrows(IllegalStateException.class, copy::markLost);
        assertThrows(IllegalStateException.class, () -> student.borrow(copy, DAY));
    }

    @Test
    void objectDiagramSituation() {
        Author second = new Author("Second author");
        book.addAuthor(second);
        Copy c2 = new Copy("C-002", book);
        Member teacher = new TeacherMember("T-01", "Teacher 1", "t1@example.org", "Computer Science");

        Loan l1 = student.borrow(copy, DAY);
        Loan l2 = student.borrow(c2, DAY);
        Reservation r = teacher.reserve(book, DAY.plusDays(1));

        assertEquals(2, book.getAuthors().size());
        assertTrue(second.getBooks().contains(book));
        assertTrue(author.getBooks().contains(book));
        assertEquals(2, book.getCopies().size());
        assertSame(book, copy.getBook());
        assertSame(book, c2.getBook());

        assertEquals(List.of(l1, l2), student.getLoans());
        assertSame(l1, copy.getCurrentLoan());
        assertSame(l2, c2.getCurrentLoan());
        assertSame(student, l1.getMember());
        assertSame(student, l2.getMember());
        assertEquals(0, book.availableCopies());

        assertSame(r, book.firstReservation());
        assertSame(book, r.getBook());
        assertSame(teacher, r.getMember());
        assertEquals(List.of(r), teacher.getReservations());
        assertEquals(DAY.plusDays(1), r.getDate());
    }
}
