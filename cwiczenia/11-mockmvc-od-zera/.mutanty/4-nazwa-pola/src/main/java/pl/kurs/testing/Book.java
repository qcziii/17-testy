package pl.kurs.testing;

public record Book(Long id, String title, String author, @com.fasterxml.jackson.annotation.JsonProperty("publishedYear") int year) {
}
