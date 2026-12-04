# 06. Testy zależne od kolejności i wspólnego stanu

Poziom: **średni** · Rodzaj: **napraw testy** · Teoria: [02. JUnit](../../teoria/02-junit.md) (cykl życia), [05. Złe testy](../../teoria/05-zle-testy.md) (flaky)

## Uruchomienie

```bash
./cwiczenia/06-kolejnosc-i-wspolny-stan/check.sh
```

## Zgłoszenie

„Testy koszyka raz przechodzą, raz nie. W IntelliJ uruchomione pojedynczo są zielone, wszystkie razem czerwone, a na serwerze CI za każdym razem czerwone są inne”.

Kod (`ShoppingCart`, `CartRepository`) jest poprawny. Problem jest w testach: zależą od siebie nawzajem.

## Zadanie

Popraw testy (`ShoppingCartTest`, `CartRepositoryTest`, `TestData`) tak, żeby **każdy test był niezależny**: przechodził uruchomiony sam, razem z innymi i w dowolnej kolejności.

## Jak to jest sprawdzane

`check.sh` uruchamia testy **4 razy**: w kolejności domyślnej i w trzech losowych kolejnościach metod i klas (JUnit `MethodOrderer.Random` ze stałym ziarnem, Surefire `runOrder`). Za każdym razem wszystkie testy mają przechodzić. Potem 4 mutanty (żeby nie dało się „naprawić” testów, usuwając asercje). Kodu w `src/main` nie zmieniasz.

## Wymagania

- Nie wymuszaj kolejności (`@TestMethodOrder`, `@Order`, `@TestClassOrder`) i nie używaj `@TestInstance(PER_CLASS)`: to by tylko ukryło problem.
- Nie usuwaj testów. Test, który korzysta z wyniku innego testu, ma sam przygotować sobie dane.

## Wskazówki

- Uruchom w IntelliJ każdy test osobno, a potem całą klasę. Który przechodzi tylko w towarzystwie?
- Co znaczy `static` przy polu w klasie testowej? Ile instancji klasy testowej tworzy JUnit 5 (domyślnie)?
- `@BeforeEach` vs `@BeforeAll`: co się wykonuje przed każdym testem, a co raz na klasę?
- `static final List` z `new ArrayList<>(...)`: `final` chroni referencję, a zawartość? Kto ją zmienia? Czym jest `List.of(...)`?
- W IntelliJ możesz uruchamiać testy w pętli („Repeat: until failure”), żeby złapać test niestabilny.

## Pytania dodatkowe

1. W jakiej kolejności JUnit 5 uruchamia metody testowe, jeśli jej nie wskażesz? Czy można na tym polegać?
2. Co to jest test niestabilny (flaky)? Podaj 4 typowe przyczyny.
3. Dlaczego współdzielone dane testowe powinny być niemodyfikowalne?
4. Kiedy `@TestMethodOrder` ma sens (np. testy scenariuszowe), a kiedy maskuje problem?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
