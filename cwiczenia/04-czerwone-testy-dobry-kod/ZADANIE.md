# 04. Czerwone testy, dobry kod

Poziom: **łatwy/średni (6 błędów w testach)** · Rodzaj: **napraw testy** · Teoria: [02. JUnit](../../teoria/02-junit.md), [03. AssertJ](../../teoria/03-assertj.md), [05. Złe testy](../../teoria/05-zle-testy.md)

## Uruchomienie

```bash
./cwiczenia/04-czerwone-testy-dobry-kod/check.sh
```

## Zgłoszenie

Kolega napisał testy do kalkulatora faktur (`InvoiceCalculator`) i połowa jest czerwona. Twierdzi, że kod jest zepsuty. Kod został sprawdzony przez księgową i jest **poprawny**. Zepsute są testy.

Specyfikacja kalkulatora (tak działa kod):

- kwoty to `BigDecimal` z **2 miejscami po przecinku**, zaokrąglane `HALF_UP` (0.115 → 0.12),
- netto = cena × ilość, VAT = netto × stawka (23%, 8%, 0%), brutto = netto + VAT,
- ilość 0 albo ujemna: `IllegalArgumentException` z komunikatem `Ilość musi być większa od zera: <ilość>`,
- `productNames` zwraca **zbiór** nazw bez powtórzeń, kolejność nie jest określona,
- `averageDiscount` to statystyka liczona na `double`.

## Zadanie

Popraw **testy** (`InvoiceCalculatorTest`) tak, żeby przechodziły i dalej sprawdzały to, co mają sprawdzać. Każdy czerwony test ma inną przyczynę.

## Wymagania

- Nie zmieniaj kodu w `src/main`.
- Nie usuwaj testów ani asercji. `check.sh` uruchamia testy na **8 mutantach** (celowo zepsutych wersjach kodu): jeśli „naprawisz” test, wyrzucając z niego asercję, mutant przeżyje i zobaczysz FAIL.
- Możesz przepisać asercje na AssertJ, jeśli chcesz.

## Wskazówki

- `new BigDecimal("24.6").equals(new BigDecimal("24.60"))`: ile to jest? A `compareTo`? Co robi AssertJ-owe `isEqualByComparingTo`?
- `new BigDecimal(5.66)` i `new BigDecimal("5.66")`: wypisz obie wartości.
- Ile to jest 23% z 0.50 i jak zaokrągla `HALF_UP`? Kto ma rację: test czy specyfikacja?
- Czy `HashSet` gwarantuje jakąkolwiek kolejność?
- `0.1 + 0.2 + 0.3` w `double`: wypisz wynik. Jak porównywać liczby zmiennoprzecinkowe (`assertEquals(expected, actual, delta)`, `isCloseTo`)?
- Jaki wyjątek rzuca kod według specyfikacji? Czy sprawdzanie **całego** komunikatu słowo w słowo to dobry pomysł?

## Pytania dodatkowe

1. Dlaczego `BigDecimal.equals` uwzględnia skalę? Kiedy to przeszkadza, a kiedy pomaga?
2. Dlaczego nigdy nie tworzymy `BigDecimal` z `double`? Co zamiast tego?
3. Test zależny od kolejności `HashSet` może przechodzić latami i nagle przestać. Kiedy?
4. Kiedy w teście sprawdzać cały komunikat wyjątku, a kiedy jego fragment?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
