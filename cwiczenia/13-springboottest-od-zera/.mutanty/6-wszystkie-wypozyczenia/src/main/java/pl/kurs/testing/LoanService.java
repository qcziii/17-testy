package pl.kurs.testing;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanService {

    static final int LIMIT = 3;

    private final BookRepository books;
    private final LoanRepository loans;

    public LoanService(BookRepository books, LoanRepository loans) {
        this.books = books;
        this.loans = loans;
    }

    @Transactional
    public Loan borrow(long bookId, String reader) {
        Book book = books.findById(bookId).orElseThrow(() -> new LibraryExceptions.NotFound("Nie ma książki " + bookId));
        if (!book.isAvailable()) {
            throw new LibraryExceptions.Conflict("Książka " + bookId + " jest wypożyczona");
        }
        if (loans.countByReaderAndActiveTrue(reader) >= LIMIT) {
            throw new LibraryExceptions.LimitReached("Czytelnik " + reader + " ma już " + LIMIT + " książki");
        }
        book.setAvailable(false);
        return loans.save(new Loan(book, reader));
    }

    @Transactional
    public Loan giveBack(long loanId) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new LibraryExceptions.NotFound("Nie ma wypożyczenia " + loanId));
        if (!loan.isActive()) {
            throw new LibraryExceptions.Conflict("Wypożyczenie " + loanId + " już zwrócono");
        }
        loan.setActive(false);
        loan.getBook().setAvailable(true);
        return loan;
    }

    @Transactional(readOnly = true)
    public List<Loan> activeLoans(String reader) {
        return loans.findAll().stream().filter(l -> l.getReader().equals(reader)).toList();
    }

    @Transactional(readOnly = true)
    public Book book(long id) {
        return books.findById(id).orElseThrow(() -> new LibraryExceptions.NotFound("Nie ma książki " + id));
    }
}
