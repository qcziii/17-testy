# 22. H2 to nie PostgreSQL: przenieś testy na Testcontainers

Poziom: **średni** · Rodzaj: **napraw testy** · Teoria: [09. Testcontainers](../../teoria/09-testcontainers.md) · Wymaga: **Docker**

## Uruchomienie

```bash
./cwiczenia/22-h2-to-nie-postgres/check.sh
```

## Zgłoszenie

> Program lojalnościowy działa na produkcji (PostgreSQL 17) od tygodnia i klienci są zadowoleni. Ale testy `PointsRepositoryTest` są czerwone od pierwszego dnia: `BadSqlGrammar` przy `insert`. Ktoś zaproponował, żeby „poprawić SQL tak, żeby działał na H2”. Kierownik zespołu się nie zgodził: kod jest dobry, to testy sprawdzają go na **innej bazie** niż produkcyjna.

Testy działają na H2 w „trybie PostgreSQL” (`src/test/resources/application.yml`, zależność `h2` w `pom.xml`). H2 udaje PostgreSQL tylko częściowo: nie zna `ON CONFLICT ... DO UPDATE`.

## Zadanie

1. Przenieś testy na **prawdziwy PostgreSQL w kontenerze** (Testcontainers 2 + `@ServiceConnection`).
2. Usuń H2 z testów: zależność z `pom.xml` i konfigurację `jdbc:h2` z `src/test`.
3. Dodaj do `pom.xml` potrzebne zależności testowe (wersje zarządza Spring Boot, nie podawaj ich).
4. Kodu w `src/main` nie zmieniasz. Trzy istniejące testy mają zostać i przechodzić; możesz dopisać kolejne.

## Jak to jest sprawdzane

- testy przechodzą (min. 3), używają `PostgreSQLContainer`;
- w `src/test` nie ma `jdbc:h2`, w `pom.xml` nie ma `h2`;
- `src/main` bez zmian;
- testy wykrywają **3 mutanty** (popsute kopie `PointsRepository`).

## Wskazówki

- Zależności testowe: `org.springframework.boot:spring-boot-testcontainers`, `org.testcontainers:testcontainers-postgresql`, `org.testcontainers:testcontainers-junit-jupiter`. Stare nazwy z Testcontainers 1 (`org.testcontainers:postgresql`) **nie mają wersji** w BOM Spring Boot 4.
- Po usunięciu `src/test/resources/application.yml` aplikacja wzięłaby adres produkcyjny z `src/main/resources/application.yml`. `@ServiceConnection` go nadpisuje.
- Zajrzyj do ćwiczenia 21, jeśli nie pamiętasz, jak wygląda klasa testowa z kontenerem.

## Pytania dodatkowe

1. Jakie inne różnice między H2 a PostgreSQL mogą sprawić, że test na H2 przechodzi, a produkcja się sypie (albo odwrotnie)? Podaj co najmniej trzy.
2. Mutant „remis bez kolejności” usuwa `customer` z `order by`. Dlaczego taki błąd potrafi przejść testy na jednej bazie, a na drugiej nie, i dlaczego bywa niestabilny?
3. Kiedy H2 w testach ma jednak sens?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`.
