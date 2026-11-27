package library.model;

import java.time.LocalDate;

public class Loan {

    private static final int LOAN_DAYS = 14;

    private final Member member;
    private final Copy copy;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;        

    // constructeur "package" : seul Member.borrow(...) l'appelle
    Loan(Member member, Copy copy, LocalDate loanDate) {
        this.member = member;
        this.copy = copy;
        this.loanDate = loanDate;
        this.dueDate = loanDate.plusDays(LOAN_DAYS);
        member.addLoan(this);
        copy.addLoan(this);
        copy.setStatus(CopyStatus.BORROWED);
    }

    public boolean isInProgress() {
        return returnDate == null;
    }

    public void close(LocalDate day) {
        if (!isInProgress()) {
            throw new IllegalStateException("Loan already closed");
        }
        returnDate = day;
        copy.setStatus(CopyStatus.AVAILABLE);
    }

    public boolean isLate(LocalDate today) {
        LocalDate reference = isInProgress() ? today : returnDate;
        return reference.isAfter(dueDate);
    }

    public Member getMember() { return member; }
    public Copy getCopy() { return copy; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
}
