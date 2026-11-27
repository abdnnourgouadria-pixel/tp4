package library.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Member {

    private final String memberNumber;
    private final String name;
    private final String email;
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    protected Member(String memberNumber, String name, String email) {
        this.memberNumber = memberNumber;
        this.name = name;
        this.email = email;
    }

    public abstract int maxLoans();

    public int currentLoanCount() {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isInProgress()) {
                count++;
            }
        }
        return count;
    }

    public boolean canBorrow() {
        return currentLoanCount() < maxLoans();
    }

    public Loan borrow(Copy copy, LocalDate day) {
        if (!canBorrow()) {
            throw new IllegalStateException("Loan limit reached");
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy is not available");
        }
        return new Loan(this, copy, day);
    }

    public Reservation reserve(Book book, LocalDate day) {
        return new Reservation(this, book, day);
    }

    public String getMemberNumber() { return memberNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public List<Loan> getLoans() {
        return Collections.unmodifiableList(loans);
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    void addLoan(Loan loan) {
        loans.add(loan);
    }

    void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }
}
