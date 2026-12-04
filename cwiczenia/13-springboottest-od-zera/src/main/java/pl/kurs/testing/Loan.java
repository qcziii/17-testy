package pl.kurs.testing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Book book;
    private String reader;
    private boolean active = true;

    protected Loan() {
    }

    public Loan(Book book, String reader) {
        this.book = book;
        this.reader = reader;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public String getReader() { return reader; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
