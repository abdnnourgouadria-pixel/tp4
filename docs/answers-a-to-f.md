   Answers to questions a to f

a 

The constructor of `Loan` has package visibility so that only `Member.borrow(Copy, LocalDate)` creates loans. That method checks that the member can borrow (`canBorrow()`) and that the copy is available. If any class could call `new Loan(...)`, these checks could be bypassed: a student could hold six loans, a copy could be borrowed twice, and a loan could be registered in only one of its two ends (member or copy), which breaks the consistency of the bidirectional associations. Note that package visibility only closes the door to classes outside `library.model`.

b 


The constructor of `Book` takes a first author and throws `IllegalArgumentException` if it is `null`; and there is no operation to remove an author. So a book always has at least one author. The multiplicity that the constructors cannot guarantee is the other end, `1..*` books for each author: an `Author` is created before its book, so it exists for a moment with no book. It can be checked by a consistency operation (for example `isValid()`), or by a test that goes through all the authors and verifies that `getBooks()` is not empty.

c 


If a getter returned the internal list, any client could add or remove elements (`member.getLoans().add(x)`, `.clear()`), changing one end of an association without the other end, and destroying the history. An unmodifiable view gives read-only access: any modification throws `UnsupportedOperationException` (tested in `gettersReturnUnmodifiableCollections`). Changes go only through the operations that keep both ends consistent (`borrow`, `addAuthor`, ...).

d         


A loan does not know today's date. Using `LocalDate.now()` inside `isLate()` would make the result depend on the system clock, so tests would not be repeatable. Passing `today` as a parameter makes the operation deterministic and testable. The diagram is not wrong: Figure 1 is a domain (analysis) model that says what a loan can answer; the design model adds the parameter and the Java types.

e         


In Java the class of an object is fixed for its whole life: a `StudentMember` cannot become a `TeacherMember`. We would have to create a new `TeacherMember`, copy the data, and the old loans and reservations would stay linked to the old object (history lost or to be moved by hand). Alternative design: replace the generalization by an attribute or by delegation. Simple version: one concrete class `Member` with an enumeration attribute `category` (STUDENT, TEACHER) giving the maximum number of loans. More flexible version: `Member` has a `MemberType` object with `maxLoans()`; changing category means replacing this object. (Match this proposal with the name given in Table 4.4 of the course, which is not reproduced in the TP file.)

f                


Bidirectional: Author–Book, Copy–Book, Copy–Loan, Member–Loan, Member–Reservation. Unidirectional: Book → Reservation (see the navigability table). Cost: both ends must be updated together or the objects become inconsistent; more fields and more code; stronger coupling between the classes; risk of infinite loops in `toString`, `equals` or serialization; and operations that update the other end must be protected (package visibility).
