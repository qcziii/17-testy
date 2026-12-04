package pl.kurs.testing;

import java.util.Set;

public record Book(String isbn, String title, String author, int year, Set<String> tags) {
}
