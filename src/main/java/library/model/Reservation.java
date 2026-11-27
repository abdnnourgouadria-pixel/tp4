package library.model;

import java.time.LocalDate;

public class Reservation {

    private final Member member;
    private final LocalDate date;

    // constructeur "package" : seul Member.reserve(...) l'appelle
    Reservation(Member member, Book book, LocalDate date) {
        this.member = member;
        this.date = date;
        member.addReservation(this);
        book.addReservation(this);
    }

    public Member getMember() { return member; }
    public LocalDate getDate() { return date; }
}
