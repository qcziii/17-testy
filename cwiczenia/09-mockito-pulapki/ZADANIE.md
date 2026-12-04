# 09. Pułapki Mockito

Poziom: **średni (6 błędów w testach)** · Rodzaj: **napraw testy** · Teoria: [04. Mockito](../../teoria/04-mockito.md) (pułapki)

## Uruchomienie

```bash
./cwiczenia/09-mockito-pulapki/check.sh
```

## Zgłoszenie

Nowa osoba w zespole napisała testy `ReminderService` (przypomnienia o zaległych fakturach). Wszystkie są czerwone, a wyjątki brzmią dziwnie: `NullPointerException`, `PotentialStubbingProblem`, `InvalidUseOfMatchersException`, `TooManyActualInvocations`. Kod jest poprawny.

Specyfikacja `ReminderService`:

- `sendReminders()`: bierze klientów z zaległościami **na dziś** (dziś = z wstrzykniętego `Clock`), wysyła **jeden** mail każdemu, kto ma zaległość większą od 0 i **nie jest VIP**; zwraca liczbę wysłanych maili,
- `remindOne(id)`: mail do jednego klienta (także VIP); nieznany klient: `NoSuchElementException`, brak zaległości: `IllegalStateException`,
- mail: adres klienta, temat i treść z `ReminderTemplates`.

## Zadanie

Napraw testy w `ReminderServiceTest` i `RemindOneTest`. Każdy błąd ma inną przyczynę; po naprawieniu jednego może się pokazać następny.

## Wymagania

- Nie zmieniaj kodu w `src/main` i nie usuwaj testów.
- Nie wyłączaj ścisłych stubów (`lenient()`, `@MockitoSettings(strictness = LENIENT)`): Mockito zgłasza je, bo test naprawdę ma błąd.
- `check.sh` uruchamia testy na 6 mutantach.

## Wskazówki

- `NullPointerException` na polu z `@Mock`: kto tworzy mocki z adnotacji? Czego brakuje w klasie testowej?
- `@Mock Clock`: co zwróci `clock.instant()` w mocku? Czy obiekty-wartości (zegar, daty, proste klasy bez zależności) w ogóle warto mockować? Jak `@InjectMocks` tworzy obiekt i co wstawia za argument konstruktora, którego nie ma wśród mocków?
- `PotentialStubbingProblem`: stub był przygotowany dla innych argumentów niż te, z którymi kod naprawdę woła metodę. Jaki dzień pokazuje zegar w teście?
- `InvalidUseOfMatchersException`: jeśli w wywołaniu jest jeden matcher (`eq`, `any`...), to wszystkie argumenty muszą być matcherami.
- Szpieg (`spy`): `when(spy.metoda(...))` **wywołuje prawdziwą metodę** jeszcze w trakcie przygotowania stubu. Jak to obejść (`doReturn(...).when(spy).metoda(...)`)?
- `verify(mock)` znaczy „dokładnie raz”. Ile maili powinno pójść według specyfikacji?

## Pytania dodatkowe

1. Dlaczego Mockito w trybie strict stubs zgłasza nieużyte stuby jako błąd?
2. Czym się różni `when(...).thenReturn(...)` od `doReturn(...).when(...)`? Kiedy trzeba użyć drugiego?
3. Co mockować, a czego nie (zegar, rekordy, kolekcje, własne proste klasy)?
4. Kiedy `@InjectMocks` jest wygodny, a kiedy lepiej utworzyć testowany obiekt konstruktorem?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
