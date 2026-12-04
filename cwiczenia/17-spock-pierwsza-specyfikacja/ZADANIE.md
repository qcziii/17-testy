# 17. Spock: pierwsza specyfikacja

Poziom: **łatwy/średni** · Rodzaj: **napisz od zera** · Teoria: [08. Groovy i Spock](../../teoria/08-groovy-i-spock.md)

## Uruchomienie

```bash
./cwiczenia/17-spock-pierwsza-specyfikacja/check.sh
```

## Zadanie

`ShippingCostCalculator` (Java) liczy koszt wysyłki. Kod działa. Napisz specyfikację w **Spocku** (testy w Groovy): `src/test/groovy/pl/kurs/testing/ShippingCostCalculatorSpec.groovy`.

Regulamin wysyłki (kwoty w groszach), `cost(grams, express, orderValue)`:

| Waga paczki | Cena standardowa |
|---|---|
| do 1 kg włącznie (1-1000 g) | 9,99 zł (`999`) |
| powyżej 1 kg do 5 kg włącznie | 14,99 zł (`1499`) |
| powyżej 5 kg do 20 kg włącznie | 24,99 zł (`2499`) |

- ekspres (`express = true`): **2 ×** cena standardowa, zawsze płatny,
- zamówienie za **200 zł lub więcej** (`orderValue >= 20000`): wysyłka standardowa za darmo,
- waga 0 lub ujemna: `IllegalArgumentException`; powyżej 20 kg: `IllegalArgumentException`.

## Jak to jest sprawdzane

Specyfikacja ma przechodzić i wykryć **7 mutantów**. Co najmniej 10 przypadków (każdy wiersz `where:` to osobny przypadek), blok `where:`, `thrown()`, bez JUnit. Kodu w `src/main` nie zmieniasz.

## Wymagania

- Klasa w Groovy dziedziczy po `spock.lang.Specification`, nazwa kończy się na `Spec` (tak skonfigurowany jest Surefire w głównym `pom.xml`).
- Plik w `src/test/groovy/...`. Kompiluje go `gmavenplus-plugin` (jest już w `pom.xml` ćwiczenia).

## Wskazówki

```groovy
class ShippingCostCalculatorSpec extends Specification {

    def calculator = new ShippingCostCalculator()

    def "paczka #grams g kosztuje #expected gr"() {
        expect:
        calculator.cost(grams, false, 0) == expected

        where:
        grams | expected
        1     | 999
        // ...
    }
}
```

- `expect:` dla prostych sprawdzeń, `given:` / `when:` / `then:` dla scenariuszy. Każde wyrażenie w `then:` i `expect:` to asercja (nie piszesz `assert`).
- Wyjątek: `when: calculator.cost(0, false, 0)` i `then: thrown(IllegalArgumentException)`.
- `#grams` w nazwie metody wstawia wartość z tabeli: w raporcie zobaczysz każdy przypadek osobno.
- Granice! 1000 i 1001 g, 5000 i 5001 g, 20000 i 20001 g, zamówienie 19999 i 20000 gr.

## Pytania dodatkowe

1. Jakie bloki ma Spock (`given`, `when`, `then`, `expect`, `where`, `cleanup`) i do czego służy każdy?
2. Dlaczego w bloku `then:` nie trzeba pisać `assert`? Gdzie jednak trzeba?
3. Czym tabela `where:` różni się od `@ParameterizedTest` + `@CsvSource` z JUnit?
4. Jak Spock pokazuje błąd asercji (power assert)? Porównaj z JUnit.

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
