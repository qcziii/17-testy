# 02. Testy parametryzowane: walidator PESEL

Poziom: **łatwy/średni** · Rodzaj: **napisz od zera** · Teoria: [02. JUnit](../../teoria/02-junit.md) (testy parametryzowane)

## Uruchomienie

```bash
./cwiczenia/02-testy-parametryzowane/check.sh
```

## Zadanie

Klasa `Pesel` sprawdza numer PESEL i odczytuje z niego datę urodzenia oraz płeć. Kod działa poprawnie. Napisz testy w klasie `src/test/java/pl/kurs/testing/PeselTest.java`, **używając testów parametryzowanych**: jedna metoda testowa, wiele zestawów danych.

Reguły PESEL:

- dokładnie 11 cyfr, same cyfry,
- cyfry 1-6 to data `RRMMDD`; stulecie jest zakodowane w miesiącu: 1800-1899 miesiąc **+80**, 1900-1999 miesiąc bez zmian, 2000-2099 miesiąc **+20** (np. `0232...` to grudzień 2002),
- data musi istnieć (nie ma 30 lutego ani 31 kwietnia; 29 lutego tylko w roku przestępnym),
- 10. cyfra: nieparzysta = mężczyzna, parzysta = kobieta,
- 11. cyfra to cyfra kontrolna: `suma = c1*1 + c2*3 + c3*7 + c4*9 + c5*1 + c6*3 + c7*7 + c8*9 + c9*1 + c10*3`, kontrolna = `(10 - suma % 10) % 10`.

API:

| Metoda | Zachowanie |
|---|---|
| `Pesel.isValid(String)` | `true`/`false`, dla `null` też `false` (bez wyjątku) |
| `Pesel.birthDate(String)` | data urodzenia; dla niepoprawnego numeru `IllegalArgumentException` |
| `Pesel.gender(String)` | `Gender.MALE` / `Gender.FEMALE`; dla niepoprawnego `IllegalArgumentException` |

Poprawne numery do testów (sprawdzone):

| PESEL | Data urodzenia | Płeć |
|---|---|---|
| `44051401359` | 1944-05-14 | mężczyzna |
| `90010100023` | 1990-01-01 | kobieta |
| `02323104577` | 2002-12-31 | mężczyzna |
| `00222903064` | 2000-02-29 | kobieta |
| `85062000940` | 1985-06-20 | kobieta |
| `80850302189` | 1880-05-03 | kobieta |

Niepoprawne zbuduj sam: zmień cyfrę kontrolną, dodaj albo usuń cyfrę, wstaw literę, wymyśl nieistniejącą datę (pamiętaj, że wtedy musisz policzyć cyfrę kontrolną, żeby test sprawdzał datę, a nie sumę kontrolną).

## Jak to jest sprawdzane

Jak w ćwiczeniu 01: Twoje testy mają przechodzić na kodzie z repo i **wywracać się na 7 celowo zepsutych wersjach** `Pesel` (mutanty w `.mutanty/`). Do tego co najmniej 15 przypadków testowych (każdy wiersz `@CsvSource` to osobny przypadek), `@ParameterizedTest` i co najmniej jeden test z kilkoma argumentami (`@CsvSource` albo `@MethodSource`). Kodu w `src/main` nie zmieniasz.

## Wskazówki

- `@ParameterizedTest` + `@ValueSource(strings = {...})` dla listy numerów, które mają być poprawne (albo niepoprawne).
- `@CsvSource({"44051401359, 1944-05-14, MALE", ...})`: JUnit sam zamieni `1944-05-14` na `LocalDate`, a `MALE` na enum.
- `@NullAndEmptySource` dorzuca przypadki `null` i `""`.
- Nadaj czytelną nazwę przypadkom: `@ParameterizedTest(name = "{0} jest poprawny")`.
- Czy testujesz numer z cyfrą kontrolną 0? Numer osoby urodzonej po 2000 roku? W XIX wieku? Każda gałąź kodu to osobny przypadek.

## Pytania dodatkowe

1. Czym się różni `@ValueSource`, `@CsvSource` i `@MethodSource`? Kiedy który?
2. Dlaczego przy teście nieistniejącej daty trzeba policzyć poprawną cyfrę kontrolną?
3. Co to jest podział na klasy równoważności i wartości brzegowe? Pokaż je na przykładzie PESEL.
4. Jak JUnit zamienia tekst z `@CsvSource` na `LocalDate` albo enum?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
