package library.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Copy {

    private final String inventoryNumber;
    private final Book book;
    private CopyStatus status = CopyStatus.AVAILABLE;
    private final List<Loan> loans = new ArrayList<>();

    public Copy(String inventoryNumber, Book book) {
        if (book == null) {
            throw new IllegalArgumentException("A copy needs a book");
        }
        this.inventoryNumber = inventoryNumber;
        this.book = book;
        book.addCopy(this);          
    }

    public boolean isAvailable() {
        return status == CopyStatus.AVAILABLE;
    }

    public Loan getCurrentLoan() {
        for (Loan loan : loans) {
            if (loan.isInProgress()) {
                return loan;
            }
        }
        return null;
    }

    public void markLost() {
        if (!isAvailable()) {
            throw new IllegalStateException("Only an available copy can be marked lost");
        }
        status = CopyStatus.LOST;
    }

    public String getInventoryNumber() { return inventoryNumber; }
    public Book getBook() { return book; }
    public CopyStatus getStatus() { return status; }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    // méthodes "package" : réservées à Loan
    void addLoan(Loan loan) {
        loans.add(loan);
    }

    void setStatus(CopyStatus status) {
        this.status = status;
    }
}
