# 05. Złe testy: fałszywie zielone, kruche i zależne od siebie

Ćwiczenia: [04](../cwiczenia/04-czerwone-testy-dobry-kod/ZADANIE.md), [05](../cwiczenia/05-falszywie-zielone/ZADANIE.md), [06](../cwiczenia/06-kolejnosc-i-wspolny-stan/ZADANIE.md), [07](../cwiczenia/07-u-mnie-dziala-na-ci-nie/ZADANIE.md), [10](../cwiczenia/10-test-czy-kod/ZADANIE.md).

Zły test jest gorszy niż brak testu: daje fałszywe poczucie bezpieczeństwa albo uczy zespół ignorować czerwone buildy.

## 1. Fałszywie zielone: test, który nie może nie przejść

| Objaw | Dlaczego zielony | Poprawka |
|---|---|---|
| `assertThat(result);` | brak metody sprawdzającej | `assertThat(result).isEqualTo(...)` |
| `try { kod(); } catch (XException e) { }` | gdy wyjątku nie ma, test i tak przechodzi | `assertThatThrownBy(...)` albo `fail()` po `kod()` |
| `assertThrows(RuntimeException.class, () -> ...)` | łapie każdy błąd, też NPE z przygotowania | konkretny typ wyjątku, w lambdzie tylko testowane wywołanie |
| `@org.junit.Test` w projekcie JUnit Jupiter | test w ogóle nie jest uruchamiany | `@org.junit.jupiter.api.Test` |
| klasa `XxxCheck`, `XxxTestCase2` | Surefire jej nie uruchamia | nazwa `XxxTest` |
| `@Disabled` „na chwilę” sprzed roku | pominięty test to nie zielony test | napraw albo usuń |
| asercja w pętli po pustej liście | zero iteracji = zero asercji | najpierw `hasSize(n)` |
| test sprawdza mocka, nie kod (`when(x).thenReturn(5); assertThat(x.get()).isEqualTo(5)`) | testuje Mockito | sprawdzaj wynik testowanej klasy |

**Jak się bronić:** zobacz test **czerwony** przynajmniej raz. Napisz test przed poprawką błędu albo na chwilę zepsuj kod (np. odwróć warunek) i sprawdź, czy test to zauważy. To ręczna wersja mutantów z `check.sh`.

## 2. Kruche: czerwone, choć kod jest dobry

| Objaw | Poprawka |
|---|---|
| `assertEquals(new BigDecimal("2.5"), wynik)`, a wynik to `2.50` | `isEqualByComparingTo("2.5")` albo świadomie sprawdź skalę |
| `new BigDecimal(0.1)` w danych testowych | `new BigDecimal("0.1")` |
| `assertEquals(0.3, 0.1 + 0.2)` | `isCloseTo(0.3, within(1e-9))` albo liczby całkowite (grosze) |
| `containsExactly` na `HashSet` | `containsExactlyInAnyOrder` |
| porównanie całego JSON-a jako napisu | `jsonPath` na wybranych polach |
| porównanie całego komunikatu wyjątku, gdy liczy się typ | typ + `hasMessageContaining` z kluczową informacją |
| `LocalDate.now()`, `Locale.getDefault()`, `"C:\\temp"` | `Clock`, jawny `Locale`, `Path.of(...)`/`@TempDir` ([10](10-testy-na-ci.md)) |
| `Thread.sleep(500)` „żeby zdążyło” | czekanie na warunek (np. Awaitility) albo usunięcie asynchroniczności z testu |

Zasada: test ma sprawdzać **kontrakt** (co obiecuje kod), a nie przypadkowe szczegóły (kolejność w `HashSet`, spacje w JSON-ie).

## 3. Zależne od siebie: przechodzą tylko w jednej kolejności

```java
class CartTest {
    static CartRepository repository = new CartRepository();      // wspólne dla wszystkich testów!

    @Test void addItem()  { repository.save(...); assertThat(repository.count()).isEqualTo(1); }
    @Test void emptyCart() { assertThat(repository.count()).isZero(); }  // zależy, czy addItem był pierwszy
}
```

Źródła wspólnego stanu: pola `static`, singletony, **mutowalne stałe** (`static final List<Item> BREAKFAST = new ArrayList<>(...)`, które któryś test modyfikuje), baza danych, pliki, właściwości systemowe.

Poprawki: świeży obiekt w `@BeforeEach`, niezmienne dane testowe (`List.of(...)`, rekordy) albo metoda tworząca nowe dane przy każdym wywołaniu, sprzątanie bazy przed testem. **Nie** naprawiaj przez `@Order`: to tylko zamraża jedną szczęśliwą kolejność.

Wykrywanie: uruchom testy w losowej kolejności i w odwrotnej kolejności klas:

```bash
mvn test -Dsurefire.runOrder=reversealphabetical \
         -Djunit.jupiter.testmethod.order.default='org.junit.jupiter.api.MethodOrderer$Random'
```

## 4. Czerwony test: błąd w teście czy w kodzie?

Nie „poprawiaj” oczekiwanej wartości w teście tylko po to, żeby był zielony. Najpierw ustal, **co jest prawdą**:

1. Przeczytaj specyfikację (zgłoszenie, Javadoc, regulamin). Policz oczekiwany wynik **ręcznie**.
2. Jeśli test zgadza się ze specyfikacją, błąd jest w kodzie: popraw kod.
3. Jeśli test przeczy specyfikacji, popraw test i zapisz w nim, skąd wziąłeś wartość.
4. Jeśli specyfikacja jest niejasna, zapytaj (w pracy: analityka, autora zgłoszenia), zamiast zgadywać.

## Pytania sprawdzające

1. Wymień pięć sposobów, w jakie test może być zielony, choć niczego nie sprawdza.
2. Jak upewnić się, że nowy test potrafi być czerwony?
3. Dlaczego `assertEquals(new BigDecimal("2.5"), new BigDecimal("2.50"))` nie przechodzi?
4. Jak wykryć testy zależne od kolejności? Dlaczego `@Order` nie jest poprawką?
5. Test oczekuje 1800, kod zwraca 2800. Co robisz, zanim cokolwiek zmienisz?
