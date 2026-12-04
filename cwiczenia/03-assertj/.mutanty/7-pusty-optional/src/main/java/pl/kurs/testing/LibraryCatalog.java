package pl.kurs.testing;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class LibraryCatalog {

    private final Map<String, Book> books = new LinkedHashMap<>();

    /** Adds a book; a second book with the same ISBN is rejected with IllegalStateException. */
    public void add(Book book) {
        if (books.containsKey(book.isbn())) {
            throw new IllegalStateException("Książka o ISBN " + book.isbn() + " już jest w katalogu");
        }
        books.put(book.isbn(), book);
    }

    public int size() {
        return books.size();
    }

    /** Books of the author (letter case ignored), oldest first; same year: by title. */
    public List<Book> findByAuthor(String author) {
        return books.values().stream()
                .filter(b -> b.author().equalsIgnoreCase(author))
                .sorted(Comparator.comparingInt(Book::year).thenComparing(Book::title))
                .toList();
    }

    /** Books with the tag, sorted by title. */
    public List<Book> findByTag(String tag) {
        return books.values().stream()
                .filter(b -> b.tags().contains(tag))
                .sorted(Comparator.comparing(Book::title))
                .toList();
    }

    /** The newest book of the author, empty when the author has no books. */
    public Optional<Book> newestBy(String author) {
        return Optional.of(findByAuthor(author).stream().max(Comparator.comparingInt(Book::year)).orElseThrow());
    }

    /** Titles of books published in [from, to] (both inclusive), oldest first. */
    public List<String> titlesPublishedBetween(int from, int to) {
        return books.values().stream()
                .filter(b -> b.year() >= from && b.year() <= to)
                .sorted(Comparator.comparingInt(Book::year))
                .map(Book::title)
                .toList();
    }

    /** Number of books per author, authors sorted alphabetically. */
    public Map<String, Long> countByAuthor() {
        return books.values().stream()
                .collect(Collectors.groupingBy(Book::author, TreeMap::new, Collectors.counting()));
    }
}
