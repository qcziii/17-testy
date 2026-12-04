# 01. Po co testy i jak je sprawdzamy

Ćwiczenia: wszystkie, zwłaszcza [01](../cwiczenia/01-pierwsze-testy/ZADANIE.md).

## Po co

Test automatyczny to kod, który uruchamia Twój kod i **sprawdza wynik**. Daje trzy rzeczy:

1. **Bezpieczne zmiany.** Refaktoryzujesz, podbijasz wersję Spring Boota, poprawiasz błąd: testy mówią w kilkadziesiąt sekund, czy coś się zepsuło.
2. **Dokumentację, która nie kłamie.** Test `"przelew większy niż saldo rzuca InsufficientFundsException"` mówi, jak działa kod, i przestaje przechodzić, gdy kod zmieni zachowanie.
3. **Lepszy projekt.** Kod, który trudno przetestować (statyczne wywołania, `new` w środku metody, `LocalDate.now()`), zwykle trudno też zmieniać.

Test **nie dowodzi**, że kod jest poprawny. Sprawdza tylko te przypadki, które ktoś przewidział. Dlatego liczy się, **które** przypadki wybierasz.

## Piramida testów

| Poziom | Przykład | Ile trwa | Ile ich |
|---|---|---|---|
| jednostkowe | `PriceCalculator`, serwis z mockami | milisekundy | dużo |
| integracyjne / slice | `@WebMvcTest`, `@DataJpaTest`, repozytorium na PostgreSQL w kontenerze | sekundy | średnio |
| end-to-end | cała aplikacja + baza + przeglądarka | dziesiątki sekund | mało |

Im wyżej, tym test jest droższy (wolniejszy, bardziej kruchy, trudniej znaleźć przyczynę), ale sprawdza więcej „prawdziwego” systemu. Regułę biznesową (rabat od 3. dnia) sprawdzaj jak najniżej. Zapytanie SQL **musi** być sprawdzone na prawdziwej bazie: mock repozytorium niczego o nim nie powie.

## Budowa testu: given / when / then

```java
@Test
@DisplayName("wypłata większa niż saldo: wyjątek i saldo bez zmian")
void withdrawTooMuch() {
    // given (arrange): przygotuj dane
    BankAccount account = new BankAccount("Anna");
    account.deposit(10_000);                       // kwoty w groszach

    // when (act): wykonaj JEDNĄ testowaną operację
    Throwable thrown = catchThrowable(() -> account.withdraw(10_001));

    // then (assert): sprawdź wynik i skutki uboczne
    assertThat(thrown).isInstanceOf(InsufficientFundsException.class);
    assertThat(account.getBalance()).isEqualTo(10_000);
}
```

- Jeden test = jedno zachowanie. Kilka asercji jest OK, jeśli opisują to samo zachowanie.
- Nazwa mówi **co** ma się stać, a nie **jak** (`"zakup członka klubu ma 10% rabatu"`, a nie `"test2"`).
- Test sprawdza **wynik i skutki** (saldo bez zmian!), nie tylko to, że „nie wybuchło”.

## Jakie przypadki wybrać

- **Ścieżka szczęśliwa**: typowe poprawne dane.
- **Granice**: 0, 1, dokładnie limit, limit + 1, pusta lista, jeden element. Większość błędów to `<` zamiast `<=`.
- **Błędy**: `null`, ujemne kwoty, nieznany identyfikator; sprawdź **typ wyjątku** i to, że stan się nie zmienił.
- **Każda gałąź** `if` i każda reguła ze specyfikacji.

## Jak ćwiczenia sprawdzają Twoje testy: mutanty

W zadaniach „napisz od zera” `check.sh` nie wie, jakie testy napiszesz. Sprawdza więc, **czy Twoje testy łapią błędy**:

1. Uruchamia Twoje testy na poprawnym kodzie: muszą przechodzić.
2. Uruchamia je na kilku **mutantach**: kopiach kodu z jednym celowo wprowadzonym błędem (np. `>` zamiast `>=`, brak wywołania `save`, zła kolejność sortowania). Mutanty leżą w ukrytym katalogu `.mutanty/` ćwiczenia.
3. Każdy mutant musi zostać **wykryty** (zabity): przynajmniej jeden Twój test ma na nim nie przechodzić.

```
  [OK]   Wykryto błąd: wypłata dokładnie całego salda jest odrzucana
  [FAIL] NIE wykryto błędu: przelew na to samo konto jest dozwolony
```

Komunikat `NIE wykryto` mówi, jakiej reguły brakuje w Twoich testach. Nie zaglądaj do `.mutanty/`, zanim nie spróbujesz sam: to tak jak zaglądanie do odpowiedzi.

To samo robią narzędzia do **testów mutacyjnych** (np. PIT dla Javy), tylko automatycznie generują tysiące mutantów. Pokrycie kodu (coverage) mówi, które linie się **wykonały**; mutanty mówią, czy testy **zauważyłyby zmianę**. Test bez asercji ma 100% pokrycia i zabija 0 mutantów.

Inne sprawdzenia w `check.sh`:

- `Kod w src/main bez zmian`: poprawiasz testy, nie kod (wyjątek: ćwiczenie 10),
- minimalna liczba testów, wymagane albo zakazane konstrukcje (np. „bez `@DirtiesContext`”),
- w ćwiczeniach z kolejnością i CI: kilka uruchomień w różnej kolejności, strefie czasowej i języku.

## Pytania sprawdzające

1. Dlaczego zielone testy nie dowodzą, że kod jest poprawny?
2. Co jest na dole piramidy testów i dlaczego tych testów powinno być najwięcej?
3. Jakie przypadki graniczne wybierzesz dla metody „wypłata możliwa, jeśli kwota ≤ saldo”?
4. Czym jest mutant i co znaczy, że test go „zabił”?
5. Dlaczego 100% pokrycia kodu nie oznacza dobrych testów?
