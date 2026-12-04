# 03. AssertJ

Ćwiczenia: [03](../cwiczenia/03-assertj/ZADANIE.md), [04](../cwiczenia/04-czerwone-testy-dobry-kod/ZADANIE.md) i prawie wszystkie kolejne.

AssertJ to biblioteka „płynnych” asercji: `assertThat(faktyczne).cośTam(oczekiwane)`. Jest w `spring-boot-starter-test`. Zalety: podpowiedzi IDE po kropce, czytelne komunikaty błędów, gotowe asercje do kolekcji, wyjątków, dat, `Optional`.

```java
import static org.assertj.core.api.Assertions.*;
```

## Podstawy

```java
assertThat(book.title()).isEqualTo("Lalka");
assertThat(book.title()).startsWith("La").contains("lk").hasSize(5);
assertThat(price).isGreaterThan(0).isLessThanOrEqualTo(10_000);
assertThat(user).isNotNull().isNotSameAs(other);
assertThat(flag).isTrue();
assertThat(0.1 + 0.2).isCloseTo(0.3, within(1e-9));
```

**Najczęstszy błąd:** `assertThat(x);` bez żadnej metody po kropce **niczego nie sprawdza**. Kompiluje się, test jest zielony. (ćwiczenie 05)

## BigDecimal

`BigDecimal.equals` porównuje też **skalę**: `new BigDecimal("2.50").equals(new BigDecimal("2.5"))` to `false`.

```java
assertThat(total).isEqualByComparingTo("2.5");            // porównanie wartości (compareTo)
assertThat(total).isEqualTo(new BigDecimal("2.50"));      // wartość I skala: gdy skala jest częścią kontraktu
```

`new BigDecimal(0.1)` to `0.1000000000000000055511151231257827...`. Twórz z napisu: `new BigDecimal("0.1")`.

## Kolekcje

```java
assertThat(list).hasSize(3).contains("a").doesNotContain("x");
assertThat(list).containsExactly("a", "b", "c");          // te elementy, w TEJ kolejności
assertThat(list).containsExactlyInAnyOrder("c", "a", "b"); // kolejność bez znaczenia (np. HashSet)
assertThat(list).isEmpty();
assertThat(list).allMatch(b -> b.year() > 1900);

assertThat(books)
        .extracting(Book::title)                          // lista tytułów
        .containsExactly("Lalka", "Potop");

assertThat(books)
        .extracting(Book::title, Book::year)              // pary
        .containsExactly(tuple("Lalka", 1890), tuple("Potop", 1886));

assertThat(books).filteredOn(Book::available).hasSize(2);
assertThat(map).containsEntry("PL", 3).doesNotContainKey("DE");
```

- `contains` przechodzi, gdy **choć** te elementy są (mogą być też inne, w dowolnej kolejności). Do sprawdzenia „dokładnie tych i w tej kolejności” użyj `containsExactly`.
- `HashSet`/`HashMap` nie mają gwarantowanej kolejności. Test z `containsExactly` na secie może przechodzić „przypadkiem”, a po dodaniu jednego elementu przestać.

## Optional

```java
assertThat(repo.findById(1L)).isPresent();
assertThat(repo.findById(1L)).contains(expectedBook);      // Optional z tą wartością
assertThat(repo.findById(99L)).isEmpty();
assertThat(repo.findById(1L)).hasValueSatisfying(b -> assertThat(b.title()).isEqualTo("Lalka"));
```

## Wyjątki

```java
assertThatThrownBy(() -> catalog.borrow("X-1"))
        .isInstanceOf(BookNotFoundException.class)                // też podklasy
        .hasMessage("Nie ma książki X-1")
        .hasMessageContaining("X-1");

assertThatExceptionOfType(IllegalArgumentException.class)
        .isThrownBy(() -> new Pesel("123"))
        .withMessageContaining("11 cyfr");

Throwable thrown = catchThrowable(() -> account.withdraw(500));   // gdy chcesz potem sprawdzić stan
assertThat(thrown).isExactlyInstanceOf(InsufficientFundsException.class);

assertThatNoException().isThrownBy(() -> account.withdraw(100));
```

## Porównywanie obiektów

```java
assertThat(actual).usingRecursiveComparison().isEqualTo(expected);                   // pole po polu
assertThat(actual).usingRecursiveComparison().ignoringFields("id").isEqualTo(expected);
```

Rekordy mają `equals` po polach, więc dla nich zwykłe `isEqualTo` wystarczy.

## Opisy i miękkie asercje

```java
assertThat(stock).as("stan po wydaniu 3 sztuk").isEqualTo(7);

SoftAssertions.assertSoftly(soft -> {           // zbiera WSZYSTKIE błędy, a nie tylko pierwszy
    soft.assertThat(order.status()).isEqualTo(PAID);
    soft.assertThat(order.total()).isEqualTo(1999);
});
```

## Pytania sprawdzające

1. Co sprawdza `assertThat(result);` bez dalszych wywołań?
2. Kiedy użyjesz `isEqualByComparingTo`, a kiedy `isEqualTo` dla `BigDecimal`?
3. Czym różni się `contains` od `containsExactly` i od `containsExactlyInAnyOrder`?
4. Jak sprawdzić tytuły listy książek w jednej asercji?
5. Czym różni się `isInstanceOf` od `isExactlyInstanceOf` przy wyjątkach?
