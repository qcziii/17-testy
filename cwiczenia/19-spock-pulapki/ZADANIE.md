# 19. Pułapki Spocka

Poziom: **średni (4 błędy w specyfikacji)** · Rodzaj: **napraw testy** · Teoria: [08. Groovy i Spock](../../teoria/08-groovy-i-spock.md) (pułapki)

## Uruchomienie

```bash
./cwiczenia/19-spock-pulapki/check.sh
```

## Zgłoszenie

Specyfikacja `GradeReportSpec` (raport ocen ucznia) się nie kompiluje. Gorzej: po naprawieniu kompilacji jeden test jest czerwony, a dwa „zielone” niczego nie sprawdzają. Kod `GradeReport` jest poprawny.

Specyfikacja `GradeReport`:

- `averages(student)`: średnia z każdego przedmiotu, zaokrąglona `HALF_UP` do 2 miejsc, przedmioty alfabetycznie,
- `failingSubjects(student)`: przedmioty ze średnią **poniżej** 2.0,
- `certificate(student)`: `"BRAK PROMOCJI"`, gdy jakiś przedmiot jest zagrożony; inaczej `"PROMOCJA Z WYRÓŻNIENIEM"` przy średniej ze średnich co najmniej 4.75, w przeciwnym razie `"PROMOCJA"`; uczeń bez ocen: `IllegalStateException`.

## Zadanie

Napraw specyfikację tak, żeby się kompilowała, przechodziła i **naprawdę sprawdzała** to, co obiecują nazwy testów.

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **6 mutantów**. Teraz (po naprawieniu kompilacji i czerwonego testu) dwa mutanty przeżywają: to są właśnie testy, które „sprawdzają” na niby. Kodu w `src/main` nie zmieniasz i testów nie usuwasz.

## Wskazówki

- `Expected a condition, but found an assignment`: `=` to przypisanie, porównanie to `==`.
- W bloku `then:`/`expect:` każde wyrażenie najwyższego poziomu jest asercją. Ale **nie** wyrażenie wewnątrz domknięcia (`each { ... }`), które zwraca wynik do nikogo. Jak porównać całą mapę naraz? Albo dopisz `assert` w domknięciu.
- Wywołanie metody pomocniczej `void` w `then:` też nie jest asercją. W metodzie pomocniczej trzeba napisać `assert` (albo użyć `with(...)`/`verifyAll`).
- `NullPointerException`, choć w `given:` jest stub `findByStudent('ola') >> OLA`? Interakcja w `then:` (`2 * grades.findByStudent('ola')`) **zastępuje** stub z `given:`, a sama nic nie zwraca (mock zwraca `null`). Stub i liczenie wywołań tej samej metody zapisz w jednej linii: `2 * grades.findByStudent('ola') >> OLA`.
- Zawsze sprawdź, czy test potrafi być czerwony: zmień na chwilę oczekiwaną wartość.

## Pytania dodatkowe

1. Które wyrażenia w Spocku są niejawnymi asercjami, a które nie?
2. Dlaczego interakcja w `then:` „wygrywa” ze stubem z `given:`? Jak Spock przetwarza blok `then:` z interakcjami?
3. Do czego służy `with(obiekt) { ... }` i `verifyAll { ... }`?
4. Jak zapisać w Spocku, że wywołania nastąpiły w określonej kolejności?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
