# Table of navigability (Part B.1)

| Association | Direction(s) | Needed by |
|---|---|---|
| Member – Loan | bidirectional | Member→Loan: canBorrow() counts loans in progress. Loan→Member: know who borrowed the copy (design choice). |
| Loan – Copy | bidirectional | Copy→Loan: getCurrentLoan() when returning a copy. Loan→Copy: close() makes the copy available again. |
| Copy – Book | bidirectional | Copy→Book: the copy knows its book (constructor). Book→Copy: availableCopies(). |
| Book – Author | bidirectional | Book.addAuthor updates both ends; author.getBooks() used in the tests. |
| Member – Reservation | bidirectional | Member→Reservation: reservation registered in the member. Reservation→Member: who is first in the queue. |
| Book – Reservation | bidirectional | Book→Reservation: firstReservation() returns the oldest reservation (the list is sorted by date in addReservation). Reservation→Book: getBook() — the reservation knows its book. |

# Operations (Part B.2)

| Scenario | Operations |
|---|---|
| Borrow a copy | Member.borrow(Copy, LocalDate), canBorrow(), maxLoans(), currentLoanCount(), Copy.isAvailable() |
| Return it | Copy.getCurrentLoan(), Loan.close(LocalDate) (also isInProgress(), isLate(LocalDate)) |
| Reserve a book | Member.reserve(Book, LocalDate) |
| First reservation | Book.firstReservation() (oldest by date), Reservation.getBook() |
| Count available copies | Book.availableCopies() |
