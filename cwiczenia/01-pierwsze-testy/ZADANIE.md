# 01. Pierwsze testy: konto bankowe

Poziom: **łatwy** · Rodzaj: **napisz od zera** · Teoria: [01. Po co testy](../../teoria/01-po-co-testy.md), [02. JUnit](../../teoria/02-junit.md)

## Uruchomienie

```bash
./cwiczenia/01-pierwsze-testy/check.sh
```

## Zadanie

W `src/main/java/pl/kurs/testing` jest klasa `BankAccount` (konto bankowe, kwoty w groszach). Kod działa poprawnie. Napisz do niego testy jednostkowe w JUnit: utwórz klasę `src/test/java/pl/kurs/testing/BankAccountTest.java`.

Specyfikacja, którą mają sprawdzać Twoje testy:

| Operacja | Zachowanie |
|---|---|
| `new BankAccount(owner)` | nowe konto ma saldo 0; właściciel `null`, pusty albo z samych spacji: `IllegalArgumentException` |
| `deposit(amount)` | zwiększa saldo; kwota 0 albo ujemna: `IllegalArgumentException` |
| `withdraw(amount)` | zmniejsza saldo; można wypłacić całe saldo co do grosza; kwota 0 albo ujemna: `IllegalArgumentException` |
| `withdraw` ponad saldo | `InsufficientFundsException`, `getMissing()` mówi, ilu groszy brakuje; **saldo się nie zmienia** |
| `transferTo(target, amount)` | zabiera kwotę z tego konta i dodaje na konto `target`; brak środków działa jak przy `withdraw` (żadne saldo się nie zmienia); przelew na to samo konto: `IllegalArgumentException` |

## Jak to jest sprawdzane

`check.sh`:

1. uruchamia Twoje testy na kodzie z repo: wszystkie mają przechodzić,
2. sprawdza, że testów jest co najmniej 8 i że testujesz wyjątki,
3. sprawdza, że nie zmieniłeś kodu w `src/main` (tu testujesz, nie poprawiasz),
4. **uruchamia Twoje testy na 7 celowo zepsutych wersjach `BankAccount`** (tzw. mutanty, są w ukrytym katalogu `.mutanty/`). Dobry zestaw testów na każdej zepsutej wersji ma się wywrócić. Jeśli przejdzie, `check.sh` wypisze, którego błędu Twoje testy nie zauważyły.

Nie zaglądaj do `.mutanty/` przed napisaniem testów: pomyśl sam, co w tym kodzie może pójść źle. To jest najważniejsza umiejętność przy pisaniu testów.

## Wymagania

- Klasa testowa musi kończyć się na `Test` (np. `BankAccountTest`), inaczej Maven jej nie uruchomi.
- Jeden test sprawdza jedną rzecz i ma nazwę, która mówi, co sprawdza (`@DisplayName("wypłata ponad saldo rzuca wyjątek i nie zmienia salda")`).
- Każdy test w układzie **given / when / then** (przygotuj, wykonaj, sprawdź).
- Wystarczą asercje z JUnit (`assertEquals`, `assertThrows`). AssertJ poznasz w ćwiczeniu 03.

## Wskazówki

- Najwięcej błędów siedzi na **granicach**: co się dzieje dla kwoty 0? dla dokładnie całego salda? dla salda + 1 grosz?
- Po rzuceniu wyjątku sprawdź też **stan** obiektu. Wyjątek to nie wszystko: co z saldem?
- `assertThrows` zwraca wyjątek, więc możesz sprawdzić jego pola: `var ex = assertThrows(InsufficientFundsException.class, () -> ...); assertEquals(50, ex.getMissing());`.

## Pytania dodatkowe

1. Co to jest wzorzec given/when/then (Arrange/Act/Assert) i po co go stosować?
2. Dlaczego test, który sprawdza tylko, że „nie poleciał wyjątek”, jest słaby?
3. Co to jest test mutacyjny? Dlaczego 100% pokrycia kodu (coverage) nie gwarantuje, że testy wykryją błąd?
4. Dlaczego kwoty w tym kodzie są w groszach (`long`), a nie w złotych (`double`)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
