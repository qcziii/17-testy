# 24. Projekt końcowy: wypożyczalnia sprzętu

Poziom: **trudny** · Rodzaj: **napisz od zera** · Teoria: wszystkie rozdziały, zwłaszcza [04](../../teoria/04-mockito.md), [07](../../teoria/07-mockmvc.md), [08](../../teoria/08-groovy-i-spock.md), [09](../../teoria/09-testcontainers.md) · Wymaga: **Docker**

## Uruchomienie

```bash
./cwiczenia/24-projekt-koncowy/check.sh
```

## Zadanie

Mała wypożyczalnia sprzętu (rowery, kajaki) nie ma **ani jednego testu**. Napisz zestaw testów, który dobierze **właściwy rodzaj testu do każdej warstwy**:

| Klasa | Rodzaj testu | Gdzie |
|---|---|---|
| `PriceCalculator` | specyfikacja **Spock** z tabelą `where:` | `src/test/groovy/pl/kurs/testing/` |
| `RentalService` | test jednostkowy z **Mockito** (bez Springa) | `src/test/java/pl/kurs/testing/` |
| `RentalController` | **`@WebMvcTest`** + `@MockitoBean RentalService` | `src/test/java/pl/kurs/testing/` |
| `RentalRepository` | test integracyjny na **PostgreSQL z Testcontainers** | `src/test/java/pl/kurs/testing/` |

Specyfikacja jest w komentarzach Javadoc w kodzie. Najważniejsze reguły:

**`PriceCalculator.price(stawkaDzienna, dni, czlonekKlubu)`** (grosze)
- dni 1 i 2: pełna stawka; od 3. dnia: stawka −20% (w dół do pełnych groszy),
- członek klubu: −10% od całości (w dół),
- dni < 1 albo stawka < 0: `IllegalArgumentException`.

**`RentalService`**
- `rent`: zajęty sprzęt → `EquipmentUnavailableException`, **nic nie zapisuje i nikogo nie powiadamia**; w przeciwnym razie zapis od dziś (`Clock`) z terminem zwrotu *dziś + dni* i ceną z kalkulatora, potem powiadomienie klienta o **zapisanym** wypożyczeniu (z id);
- `returnEquipment`: nieznane albo już zwrócone wypożyczenie → `RentalNotFoundException`.

**`RentalController`** (`/api/rentals`)
- `POST` → 201 i wypożyczenie w JSON; zajęty sprzęt → 409; niepoprawne dane (np. 0 dni) → 400;
- `POST /{id}/return` → 204; nieznane → 404.

**`RentalRepository`** (SQL dla PostgreSQL: `returning`, `exists`)
- `save` nadaje id; `isRented` = jest niezwrócone wypożyczenie tego sprzętu;
- `markReturned` zwraca `false`, jeśli wypożyczenia nie ma albo już zostało zwrócone;
- `overdue(dzis)`: niezwrócone z terminem **przed** dziś (termin na dziś to jeszcze nie spóźnienie), od najstarszego terminu.

## Jak to jest sprawdzane

- testy przechodzą (min. 12), są wszystkie cztery rodzaje testów z tabeli,
- `src/main` bez zmian,
- testy wykrywają **9 mutantów**, po kilka w każdej warstwie. Opis niewykrytego mutanta mówi, której klasy dotyczy.

## Wskazówki

- `RentalService` dostaje `Clock`: w teście użyj `Clock.fixed(...)`, a nie mocka zegara.
- Żeby sprawdzić, **co** trafiło do `save` albo do powiadomienia, użyj `ArgumentCaptor`. Zapisane wypożyczenie z id możesz zwrócić z mocka przez `thenAnswer`.
- `@WebMvcTest(RentalController.class)` nie startuje bazy: serwis zastępujesz `@MockitoBean`.
- W teście repozytorium sprzątaj tabelę przed każdym testem.
- Nie musisz wszystkiego testować na każdym poziomie. Pomyśl, który poziom jest **najtańszy** do sprawdzenia danej reguły.

## Pytania dodatkowe

1. Której reguły nie da się uczciwie sprawdzić testem jednostkowym `RentalService` z mockiem repozytorium? Na jakim poziomie ją sprawdziłeś?
2. Ile czasu trwa każda z czterech klas testowych? Jak to się ma do „piramidy testów”?
3. Gdyby w `RentalService` dodać `@Transactional`, czy któryś z Twoich testów by to zauważył? Jaki test by zauważył?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Gratulacje, to ostatnie ćwiczenie.
