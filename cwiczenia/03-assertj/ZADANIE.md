# 03. AssertJ: katalog biblioteki

Poziom: **łatwy/średni** · Rodzaj: **napisz od zera** · Teoria: [03. AssertJ](../../teoria/03-assertj.md)

## Uruchomienie

```bash
./cwiczenia/03-assertj/check.sh
```

## Zadanie

`LibraryCatalog` przechowuje książki (`Book`: ISBN, tytuł, autor, rok, tagi) i pozwala je wyszukiwać. Kod działa poprawnie. Napisz testy w `src/test/java/pl/kurs/testing/LibraryCatalogTest.java`, **używając tylko asercji AssertJ** (`assertThat(...)`), bez `assertEquals` z JUnit.

Specyfikacja:

| Metoda | Zachowanie |
|---|---|
| `add(book)` | dodaje książkę; druga książka z tym samym ISBN: `IllegalStateException` z komunikatem zawierającym ISBN, katalog się nie zmienia |
| `findByAuthor(author)` | książki autora, **wielkość liter nie ma znaczenia**; od najstarszej, przy tym samym roku po tytule |
| `findByTag(tag)` | książki z tagiem, posortowane po tytule |
| `newestBy(author)` | najnowsza książka autora jako `Optional`; autor bez książek: pusty `Optional` |
| `titlesPublishedBetween(from, to)` | tytuły z lat od `from` do `to` **włącznie z obiema granicami**, od najstarszej |
| `countByAuthor()` | mapa autor → liczba książek, autorzy alfabetycznie |

## Jak to jest sprawdzane

Twoje testy mają przechodzić na kodzie z repo i wywracać się na **8 mutantach** (`.mutanty/`). Do tego: co najmniej 8 testów, AssertJ zamiast asercji JUnit, `extracting`/`containsExactly` przy listach, `assertThatThrownBy` przy wyjątkach. Kodu w `src/main` nie zmieniasz.

## Wskazówki

- Przygotuj w `@BeforeEach` katalog z kilkoma książkami w **pomieszanej** kolejności (jeśli dodasz je już posortowane, nie sprawdzisz sortowania).
- `assertThat(list).extracting(Book::title).containsExactly("A", "B")` sprawdza i zawartość, i kolejność. `containsExactlyInAnyOrder` tylko zawartość.
- Optional: `assertThat(opt).isEmpty()`, `assertThat(opt).get().extracting(Book::title).isEqualTo("...")`, `assertThat(opt).hasValueSatisfying(b -> ...)`.
- Mapa: `assertThat(map).containsExactly(entry("A", 2L), entry("B", 1L))` sprawdza też kolejność kluczy.
- Wyjątek: `assertThatThrownBy(() -> ...).isInstanceOf(IllegalStateException.class).hasMessageContaining("978...")`.

## Pytania dodatkowe

1. Co daje AssertJ w porównaniu z `assertEquals`? Porównaj komunikaty błędu obu przy porównaniu dwóch list.
2. Czym się różni `containsExactly`, `containsExactlyInAnyOrder` i `contains`?
3. Co robi `extracting`? A `usingRecursiveComparison()`?
4. Dlaczego `assertThat(x);` bez wywołania żadnej metody po nim niczego nie sprawdza?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
