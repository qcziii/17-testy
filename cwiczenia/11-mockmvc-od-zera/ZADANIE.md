# 11. MockMvc od zera: REST API książek

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md), [07. MockMvc](../../teoria/07-mockmvc.md)

## Uruchomienie

```bash
./cwiczenia/11-mockmvc-od-zera/check.sh
```

## Zadanie

Aplikacja Spring Boot 4 z REST API książek (`BookController`, `BookService`, `ApiErrorHandler`). Kod działa. Napisz **test warstwy webowej** kontrolera: `src/test/java/pl/kurs/testing/BookControllerTest.java` z `@WebMvcTest(BookController.class)`, w którym `BookService` jest zastąpiony mockiem (`@MockitoBean`), a żądania wysyłasz przez `MockMvc`.

Kontrakt API (to mają sprawdzać testy):

| Żądanie | Odpowiedź |
|---|---|
| `GET /api/books/{id}` | 200 i JSON `{"id":1,"title":"...","author":"...","year":1961}` |
| `GET /api/books/{id}`, brak książki (`BookNotFoundException`) | 404, `ProblemDetail` z `detail` zawierającym id |
| `GET /api/books?author=Lem` | 200 i tablica JSON z książkami autora (filtruje serwis: `findAll("Lem")`) |
| `POST /api/books` z poprawnym JSON | **201**, nagłówek `Location: /api/books/{id}`, w treści utworzona książka |
| `POST /api/books` z pustym tytułem, pustym autorem albo rokiem spoza 1450-2100 | **400**, w treści `errors` z nazwami złych pól (np. `errors.title`), serwis **nie jest wołany** |
| `DELETE /api/books/{id}` | **204** bez treści |

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **8 mutantów** (zepsute wersje kontrolera, obsługi błędów i rekordu `Book`). Do tego: co najmniej 7 testów, `@WebMvcTest`, `@MockitoBean`, `jsonPath`. Kodu w `src/main` nie zmieniasz.

## Wskazówki

- W Spring Boot 4 adnotacje testów wycinków są w osobnych modułach: `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` (zależność `spring-boot-starter-webmvc-test` jest już w `pom.xml`).
- `@MockBean` **nie istnieje** w Spring Boot 4. Jest `@MockitoBean` z `org.springframework.test.context.bean.override.mockito`.
- `mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("""{"title":"Solaris","author":"Lem","year":1961}"""))`
- `.andExpect(status().isCreated()).andExpect(header().string("Location", "/api/books/5")).andExpect(jsonPath("$.title").value("Solaris"))`
- `verify(bookService, never()).create(any())` po żądaniu z błędnymi danymi.
- Dla `DELETE`, które ma się udać, mock nic nie musi robić (metoda `void`). Dla 404: `when(bookService.get(99)).thenThrow(new BookNotFoundException(99))`.

## Pytania dodatkowe

1. Czym się różni `@WebMvcTest` od `@SpringBootTest`? Jakie beany są w kontekście `@WebMvcTest`?
2. Dlaczego w `@WebMvcTest` serwis trzeba zastąpić mockiem? Co by się stało bez `@MockitoBean`?
3. Czy MockMvc uruchamia prawdziwy serwer HTTP? Co to zmienia?
4. Dlaczego zmiana nazwy pola w rekordzie (mutant 4) to błąd, choć kod dalej się kompiluje i „działa”?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
