# 05. Fałszywie zielone testy

Poziom: **średni (5 błędów w testach)** · Rodzaj: **napraw testy** · Teoria: [05. Złe testy](../../teoria/05-zle-testy.md)

## Uruchomienie

```bash
./cwiczenia/05-falszywie-zielone/check.sh
```

## Zgłoszenie

Na produkcji wygasłe kupony dalej dają rabat, a nieznane kody są po cichu ignorowane. Kod `CouponService` już poprawiono, ale zespół pyta: **jak to możliwe, że testy były zielone?** Wszystkie testy w repo przechodzą (sprawdź w IntelliJ albo `mvn test`), a mimo to nie wykryłyby tych błędów.

Specyfikacja `CouponService.applyDiscount(code, orderTotal, today)` (kwoty w groszach):

- kod kuponu nie rozróżnia wielkości liter, spacje na początku i końcu są ignorowane,
- nieznany kod: `UnknownCouponException`,
- kupon po dacie `validUntil`: `CouponExpiredException`; w dniu `validUntil` kupon jeszcze działa,
- rabat = `orderTotal * percent / 100` (zaokrąglony w dół), ale nie więcej niż `maxDiscount`; wynik = zamówienie po rabacie.

## Zadanie

Znajdź w testach 5 problemów, przez które testy są zielone, choć niczego (albo nie tego) nie sprawdzają, i popraw je. Niektóre testy w ogóle się nie uruchamiają.

## Jak to jest sprawdzane

`check.sh` uruchamia testy na kodzie z repo (mają przechodzić), sprawdza, czy uruchamia się co najmniej 7 testów, i uruchamia je na **6 mutantach**: wersjach `CouponService` z błędami z produkcji. Teraz większość mutantów przeżywa. Po Twoich poprawkach każdy ma zostać wykryty. Kodu w `src/main` nie zmieniasz.

## Wskazówki

- Policz testy w klasie i porównaj z liczbą testów w raporcie Mavena (`Tests run: ...`). Których brakuje i dlaczego?
- Jakie nazwy klas uruchamia Surefire? Zajrzyj do `<includes>` w głównym `pom.xml`.
- Z jakiego pakietu jest każda adnotacja `@Test`? JUnit 4 i JUnit 5 to dwa różne silniki.
- Co sprawdza `assertThat(x);` bez niczego po kropce?
- Co się stanie w teście z `try { ... } catch (...) { }`, jeśli wyjątek **nie** poleci?
- `assertThrows(RuntimeException.class, ...)`: jaki wyjątek naprawdę leci w tym teście? Uruchom kod z testu w debuggerze.
- Dobry nawyk: zanim uznasz test za gotowy, zepsuj kod na chwilę i zobacz, czy test zrobi się czerwony.

## Pytania dodatkowe

1. Wymień 5 sposobów na test, który zawsze przechodzi. Jak się przed nimi bronić?
2. Dlaczego `assertThrows` z bardzo ogólnym typem wyjątku (`Exception`, `RuntimeException`) jest ryzykowny?
3. Skąd JUnit 5 wie, że ma uruchomić daną metodę? Co z metodą z `@org.junit.Test`?
4. Co to jest zasada „widziałem ten test na czerwono” (red, green, refactor w TDD)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
