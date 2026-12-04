# 10. Czerwony test: błąd w teście czy w kodzie?

Poziom: **średni** · Rodzaj: **napraw (test albo kod)** · Teoria: [05. Złe testy](../../teoria/05-zle-testy.md)

## Uruchomienie

```bash
./cwiczenia/10-test-czy-kod/check.sh
```

## Zgłoszenie

Cennik basenu (`TicketPricing`) i jego testy pisały dwie różne osoby. 4 przypadki testowe są czerwone. Tym razem **nie wiadomo, kto się pomylił**: czasem test ma rację i kod ma błąd, czasem test źle odczytał wymagania. Jedynym źródłem prawdy jest poniższy regulamin.

## Regulamin cennika (specyfikacja)

Ceny w groszach, bilet bazowy 40 zł (`4000`).

| Kto | Cena |
|---|---|
| dziecko poniżej 7 lat (0-6) | za darmo |
| uczeń 7-17 lat (włącznie) | 50% (20 zł) |
| dorosły 18-64 | 40 zł, **we wtorek 30 zł** |
| senior od 65 lat (włącznie) | 30% zniżki (28 zł), **wtorkowa promocja go nie dotyczy** (zawsze 28 zł) |

**Bilet rodzinny** (`groupPrice`): jeśli w grupie jest co najmniej 2 dorosłych (18+, seniorzy też) i co najmniej 2 dzieci (poniżej 18 lat, **także te wchodzące za darmo**), cała grupa płaci 15% mniej (suma × 85 / 100). Wiek ujemny: `IllegalArgumentException`.

## Zadanie

Dla każdego czerwonego przypadku zdecyduj, kto ma rację według regulaminu, i popraw **test albo kod**. Zapisz sobie (np. w komentarzu albo w odpowiedzi do prowadzącego), co było błędem w teście, a co w kodzie.

## Jak to jest sprawdzane

1. Twoje testy (`TicketPricingTest`) mają przechodzić; nie usuwaj przypadków testowych (co najmniej 16).
2. **Test sędziowski** (`.sedzia/`, nie zmieniaj go) sprawdza kod według regulaminu: jeśli „naprawisz” kod pod zły test, sędzia to wykryje.
3. 6 mutantów (zepsute wersje poprawnego cennika): Twoje testy mają je wykryć, więc nie da się ich „naprawić”, usuwając niewygodne przypadki.

## Wskazówki

- Przy każdym czerwonym teście najpierw przeczytaj regulamin, dopiero potem kod i test.
- Granice: 6/7 lat, 17/18, 64/65. Słowa „włącznie”, „od”, „poniżej” mają znaczenie.
- „Dzieci” w bilecie rodzinnym to wszyscy poniżej 18 lat. Jak kod je liczy?

## Pytania dodatkowe

1. Czerwony test: jak ustalasz, czy błąd jest w teście, czy w kodzie? Kto powinien rozstrzygać, gdy wymagania są niejasne?
2. Co jest gorsze: test, który przepuszcza błąd w kodzie, czy test, który zgłasza błąd, którego nie ma? Dlaczego?
3. Dlaczego „poprawienie” oczekiwanej wartości w teście na to, co zwraca kod, to niebezpieczny odruch?
4. Jak zapisać wymagania tak, żeby test i kod pisane przez różne osoby się zgadzały (przykłady w tabeli, BDD)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
