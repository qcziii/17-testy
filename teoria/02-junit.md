# 02. JUnit

Ćwiczenia: [01](../cwiczenia/01-pierwsze-testy/ZADANIE.md), [02](../cwiczenia/02-testy-parametryzowane/ZADANIE.md), [04](../cwiczenia/04-czerwone-testy-dobry-kod/ZADANIE.md), [06](../cwiczenia/06-kolejnosc-i-wspolny-stan/ZADANIE.md).

W repo jest **JUnit 6** (Jupiter 6.0, przez Spring Boot 4). Dla Ciebie to praktycznie to samo co JUnit 5: te same adnotacje z `org.junit.jupiter.api`. Różnice: wymaga Javy 17+, wszystkie moduły JUnit mają jedną wersję, stary silnik JUnit 4 (vintage) jest wycofywany.

## Klasa testowa

```java
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountTest {                 // nie musi być public

    BankAccount account;

    @BeforeEach                         // przed KAŻDYM testem
    void setUp() {
        account = new BankAccount("Anna");
        account.deposit(10_000);
    }

    @Test
    @DisplayName("wpłata zwiększa saldo")
    void deposit() {
        account.deposit(5_000);
        assertEquals(15_000, account.getBalance());
    }
}
```

Cykl życia: domyślnie JUnit tworzy **nową instancję klasy dla każdego testu**. Pola instancji nie przenoszą stanu między testami. Pola `static` przenoszą (patrz [05](05-zle-testy.md)).

| Adnotacja | Kiedy |
|---|---|
| `@BeforeEach` / `@AfterEach` | przed / po każdym teście |
| `@BeforeAll` / `@AfterAll` | raz na klasę (metoda `static`) |
| `@Disabled("powód")` | test pominięty (w tym repo `check.sh` liczy pominięty test jako błąd) |
| `@Nested` | wewnętrzna klasa grupująca testy (np. „gdy konto zablokowane”) |
| `@Timeout(2)` | test przerwany po 2 s |

## Asercje JUnit

```java
assertEquals(oczekiwane, faktyczne);                 // kolejność: najpierw OCZEKIWANE
assertEquals(0.3, 0.1 + 0.2, 1e-9);                  // double zawsze z deltą
assertTrue(list.isEmpty(), "lista powinna być pusta");
assertNull(x); assertNotNull(x); assertSame(a, b);
assertAll(() -> assertEquals(1, a), () -> assertEquals(2, b));   // wszystkie, nawet gdy pierwsza padnie

InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
        () -> account.withdraw(50_000));
assertEquals("Brakuje 40000 gr", e.getMessage());
```

- `assertThrows` przechodzi też dla **podklas** wyjątku. `assertThrows(RuntimeException.class, ...)` przepuści prawie każdy błąd, łącznie z `NullPointerException`. Podawaj **konkretny** typ.
- W lambdzie `assertThrows` umieszczaj tylko wywołanie, które ma rzucić. Jeśli w lambdzie jest też przygotowanie danych, wyjątek z przygotowania „zaliczy” test.
- W tym repo preferujemy AssertJ ([03](03-assertj.md)), ale asercje JUnit są w porządku.

## Testy parametryzowane

```java
@ParameterizedTest(name = "{0} jest poprawny")
@ValueSource(strings = {"44051401359", "02270803628"})
void valid(String pesel) {
    assertThat(Pesel.isValid(pesel)).isTrue();
}

@ParameterizedTest(name = "{0} dni po {1} gr = {2}")
@CsvSource({
        "1, 1000, 1000",
        "3, 1000, 2800",
        "'', 1000, 0"          // pusty string w apostrofach; samo puste pole = null
})
void price(int days, long rate, long expected) { ... }

@ParameterizedTest
@MethodSource("invalidPesels")
void invalid(String pesel, String why) { ... }

static Stream<Arguments> invalidPesels() {
    return Stream.of(
            Arguments.of("4405140135", "za krótki"),
            Arguments.of("44051401358", "zła cyfra kontrolna"));
}
```

Także: `@NullSource`, `@EmptySource`, `@NullAndEmptySource`, `@EnumSource(Gender.class)`, `@CsvFileSource`. Każdy zestaw argumentów to osobny test w raporcie.

## Jak Maven znajduje testy

`mvn test` uruchamia plugin **Surefire**. Domyślnie bierze tylko klasy, których nazwa pasuje do `**/Test*.java`, `**/*Test.java`, `**/*Tests.java`, `**/*TestCase.java` (w tym repo także `**/*Spec.java` dla Spocka). Klasa `CouponLimitsCheck` **nigdy się nie uruchomi**, choć IntelliJ pozwala ją odpalić ręcznie.

Druga pułapka: `@org.junit.Test` (JUnit 4) zamiast `@org.junit.jupiter.api.Test`. Bez silnika vintage taki test się kompiluje i… nie jest uruchamiany. Zielono, bo nic się nie wykonało. Sprawdzaj liczbę testów w wyniku: `Tests run: 0` to czerwona flaga.

## Kolejność testów

JUnit **nie gwarantuje** kolejności metod (jest deterministyczna, ale „nieoczywista”). Klasy uruchamia Surefire w kolejności zależnej od konfiguracji (`runOrder`). Dobre testy przechodzą w **każdej** kolejności. `@TestMethodOrder(OrderAnnotation.class)` + `@Order` istnieje, ale zwykle maskuje testy zależne od siebie (ćwiczenie 06).

Losową kolejność włączysz w `src/test/resources/junit-platform.properties`:

```properties
junit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random
```

## Pytania sprawdzające

1. Ile instancji klasy testowej tworzy JUnit dla klasy z pięcioma testami? Co z tego wynika dla pól `static`?
2. Dlaczego `assertThrows(RuntimeException.class, ...)` jest słabym testem?
3. Jak w `@CsvSource` przekazać pusty string, a jak `null`?
4. Dlaczego klasa `OrderChecks` z testami może nigdy się nie uruchomić w `mvn test`?
5. Co zobaczysz po `mvn test`, gdy wszystkie testy mają `@org.junit.Test`?
6. Dlaczego nie warto naprawiać zależności między testami przez `@Order`?
