package pl.kurs.testing;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** In-memory storage. In the controller test it is replaced by a mock (@MockitoBean). */
@Service
public class BookService {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public Book get(long id) {
        return Optional.ofNullable(books.get(id)).orElseThrow(() -> new BookNotFoundException(id));
    }

    /** All books, or only books of the author when author is not null. */
    public List<Book> findAll(String author) {
        return books.values().stream()
                .filter(b -> author == null || b.author().equalsIgnoreCase(author))
                .sorted(Comparator.comparing(Book::id))
                .toList();
    }

    public Book create(BookRequest request) {
        long id = ids.incrementAndGet();
        Book book = new Book(id, request.title(), request.author(), request.year());
        books.put(id, book);
        return book;
    }

    public void delete(long id) {
        if (books.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }
}
