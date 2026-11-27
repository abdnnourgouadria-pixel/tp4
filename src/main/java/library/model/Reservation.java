package library.model;

import java.time.LocalDate;

public class Reservation {

    private final Member member;
    private final Book book;
    private final LocalDate date;


    Reservation(Member member, Book book, LocalDate date) {
        if (book == null) {
            throw new IllegalArgumentException("A reservation needs a book");
        }
        this.member = member;
        this.book = book;
        this.date = date;
        member.addReservation(this);
        book.addReservation(this);
    }

    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public LocalDate getDate() { return date; }
}
