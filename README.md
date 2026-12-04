# Testy: JUnit, AssertJ, Mockito, Spring Boot, Spock, Testcontainers

Repo do nauki pisania i naprawiania testów w Javie: od pierwszego testu JUnit, przez Mockito i testy Spring Boot 4 (MockMvc, `@SpringBootTest`, `@DataJpaTest`), po specyfikacje w Spocku i testy integracyjne na prawdziwym PostgreSQL w Dockerze (Testcontainers).

Ma dwie części:

1. **Teoria** (`teoria/`): 10 rozdziałów z przykładami, typowymi błędami i pytaniami sprawdzającymi. Do tego [ściąga](SCIAGA.md).
2. **Ćwiczenia** (`cwiczenia/`): 24 zadania z automatycznym sprawdzaniem, dwóch rodzajów:
   - **napisz od zera**: dostajesz działający kod bez testów i piszesz testy;
   - **napraw testy**: dostajesz testy, które są czerwone (choć kod jest dobry), zielone (choć niczego nie sprawdzają), zależne od kolejności, od strefy czasowej, za wolne… i doprowadzasz je do porządku.

Zalecany sposób pracy: przeczytaj rozdział teorii, odpowiedz sobie na pytania sprawdzające na jego końcu, potem zrób ćwiczenia do tego rozdziału.

## Wymagania

- Java 21+ i Maven 3.9+
- `bash` (na Windows: Git Bash) do uruchamiania `check.sh`
- **Docker** (Docker Desktop) do ćwiczeń 21–24 (Testcontainers)
- internet przy pierwszym uruchomieniu (Maven pobiera zależności, Docker obraz `postgres:17-alpine`)

Stos: Spring Boot 4.0 (Spring 7), JUnit 6, AssertJ, Mockito 5, Groovy 5 + Spock 2.5, Testcontainers 2, H2 i PostgreSQL 17.

## Jak pracować

```bash
# automatyczne sprawdzenie jednego ćwiczenia, z katalogu głównego repo
./cwiczenia/01-pierwsze-testy/check.sh
```

Przeczytaj `ZADANIE.md` w katalogu ćwiczenia, napisz albo popraw testy, uruchom `check.sh`. Ćwiczenie jest rozwiązane, gdy `check.sh` wypisze `WYNIK: wszystkie sprawdzenia przeszły`.

Co sprawdza `check.sh`:

- kompiluje ćwiczenie i uruchamia **Twoje** testy (`mvn test`), wypisuje wynik każdego testu po polsku; gdy kontekst Springa nie wstaje, pokazuje prawdziwą przyczynę (ostatnie `Caused by`);
- że kod w `src/main` **nie został zmieniony** (poprawiasz testy, nie kod; wyjątek: ćwiczenie 10);
- minimalną liczbę testów i wymagane albo zakazane konstrukcje (np. „jest `@ParameterizedTest`”, „bez `@DirtiesContext`”);
- **mutanty**: uruchamia Twoje testy na kilku celowo zepsutych wersjach kodu. Każdy błąd musi zostać wykryty, czyli przynajmniej jeden test ma na nim nie przechodzić. Komunikat `NIE wykryto błędu: ...` mówi, jakiego przypadku brakuje w Twoich testach. Więcej w [teorii 01](teoria/01-po-co-testy.md#jak-ćwiczenia-sprawdzają-twoje-testy-mutanty);
- w niektórych ćwiczeniach: kilka uruchomień w różnej kolejności, strefie czasowej i języku albo liczbę startów kontekstu Springa.

Mutanty leżą w ukrytym katalogu `.mutanty/` każdego ćwiczenia. Nie zaglądaj tam, zanim nie spróbujesz sam.

Przydatne miejsca:

- **logi aplikacji z testu** (SQL, ostrzeżenia Springa): `cwiczenia/NN-.../target/surefire-reports/<klasa>-output.txt`,
- **pełny log Mavena**: `cwiczenia/NN-.../target/check-mvn.log`,
- **logi mutantów**: `cwiczenia/NN-.../target/mutacje/`.

Projekt otwierasz w IntelliJ jako projekt Maven: `pom.xml` w katalogu głównym otwiera wszystkie ćwiczenia naraz. Testy uruchamiasz zieloną strzałką, także w debuggerze. Dla Spocka IntelliJ potrzebuje wtyczki Groovy (jest domyślnie włączona).

## Teoria

| # | Rozdział | Ćwiczenia |
|---|---|---|
| 01 | [Po co testy i jak je sprawdzamy](teoria/01-po-co-testy.md) (piramida, given/when/then, przypadki graniczne, mutanty) | wszystkie |
| 02 | [JUnit](teoria/02-junit.md) (cykl życia, asercje, `assertThrows`, testy parametryzowane, Surefire, kolejność) | 01, 02, 04, 06 |
| 03 | [AssertJ](teoria/03-assertj.md) (`BigDecimal`, kolekcje, `extracting`, `Optional`, wyjątki) | 03, 04 i dalej |
| 04 | [Mockito](teoria/04-mockito.md) (stub, mock, spy, `verify`, `ArgumentCaptor`, matchery, strict stubs) | 08, 09, 24 |
| 05 | [Złe testy](teoria/05-zle-testy.md) (fałszywie zielone, kruche, zależne od kolejności; błąd w teście czy w kodzie) | 04, 05, 06, 07, 10 |
| 06 | [Testy w Spring Boot](teoria/06-testy-w-spring-boot.md) (slice, zmiany w Boot 4, `@MockitoBean`, cache kontekstu, dane między testami) | 11–16, 23 |
| 07 | [MockMvc](teoria/07-mockmvc.md) (żądania, `jsonPath`, statusy, walidacja, `RestTestClient`) | 11, 12, 13, 20, 24 |
| 08 | [Groovy i Spock](teoria/08-groovy-i-spock.md) (bloki, tabele `where:`, asercje niejawne, mocki i interakcje, `@SpringBean`) | 17–20, 24 |
| 09 | [Testcontainers](teoria/09-testcontainers.md) (H2 a PostgreSQL, `@Container`, `@ServiceConnection`, singleton container) | 21–24 |
| 10 | [Testy na CI](teoria/10-testy-na-ci.md) (strefa czasowa, `Locale`, ścieżki, kolejność, niestabilne testy) | 06, 07, 22, 23 |

## Ćwiczenia

| # | Ćwiczenie | Rodzaj | Poziom |
|---|---|---|---|
| 01 | [Pierwsze testy: konto bankowe](cwiczenia/01-pierwsze-testy/ZADANIE.md) | napisz od zera | łatwy |
| 02 | [Testy parametryzowane: walidator PESEL](cwiczenia/02-testy-parametryzowane/ZADANIE.md) | napisz od zera | łatwy/średni |
| 03 | [AssertJ: katalog biblioteki](cwiczenia/03-assertj/ZADANIE.md) | napisz od zera | łatwy/średni |
| 04 | [Czerwone testy, dobry kod](cwiczenia/04-czerwone-testy-dobry-kod/ZADANIE.md) | napraw testy | łatwy/średni (6 błędów w testach) |
| 05 | [Fałszywie zielone testy](cwiczenia/05-falszywie-zielone/ZADANIE.md) | napraw testy | średni (5 błędów w testach) |
| 06 | [Testy zależne od kolejności i wspólnego stanu](cwiczenia/06-kolejnosc-i-wspolny-stan/ZADANIE.md) | napraw testy | średni |
| 07 | [U mnie działa, na CI nie](cwiczenia/07-u-mnie-dziala-na-ci-nie/ZADANIE.md) | napraw testy | średni (4 problemy) |
| 08 | [Mockito od zera: zamówienia](cwiczenia/08-mockito-od-zera/ZADANIE.md) | napisz od zera | średni |
| 09 | [Pułapki Mockito](cwiczenia/09-mockito-pulapki/ZADANIE.md) | napraw testy | średni (6 błędów w testach) |
| 10 | [Czerwony test: błąd w teście czy w kodzie?](cwiczenia/10-test-czy-kod/ZADANIE.md) | napraw (test albo kod) | średni |
| 11 | [MockMvc od zera: REST API książek](cwiczenia/11-mockmvc-od-zera/ZADANIE.md) | napisz od zera | średni |
| 12 | [MockMvc po migracji na Spring Boot 4](cwiczenia/12-mockmvc-po-migracji/ZADANIE.md) | napraw testy | średni (6 błędów w teście) |
| 13 | [@SpringBootTest od zera: wypożyczalnia](cwiczenia/13-springboottest-od-zera/ZADANIE.md) | napisz od zera | średni |
| 14 | [Dane przeciekają między testami](cwiczenia/14-dane-przeciekaja/ZADANIE.md) | napraw testy | średni/trudny |
| 15 | [Kontekst Springa startuje za często](cwiczenia/15-kontekst-startuje-za-czesto/ZADANIE.md) | napraw testy (wydajność) | średni |
| 16 | [@DataJpaTest od zera: zapytania repozytorium](cwiczenia/16-datajpatest-od-zera/ZADANIE.md) | napisz od zera | średni |
| 17 | [Spock: pierwsza specyfikacja](cwiczenia/17-spock-pierwsza-specyfikacja/ZADANIE.md) | napisz od zera | łatwy/średni |
| 18 | [Spock: mocki i interakcje](cwiczenia/18-spock-mocki/ZADANIE.md) | napisz od zera | średni |
| 19 | [Pułapki Spocka](cwiczenia/19-spock-pulapki/ZADANIE.md) | napraw testy | średni (4 błędy w specyfikacji) |
| 20 | [Spock i Spring: test kontrolera](cwiczenia/20-spock-i-spring/ZADANIE.md) | napisz od zera | średni |
| 21 | [Testcontainers od zera: magazyn na PostgreSQL](cwiczenia/21-testcontainers-od-zera/ZADANIE.md) | napisz od zera | średni (Docker) |
| 22 | [H2 to nie PostgreSQL: przenieś testy na Testcontainers](cwiczenia/22-h2-to-nie-postgres/ZADANIE.md) | napraw testy | średni (Docker) |
| 23 | [Testcontainers do naprawy: kontenery, porty i wiszący JVM](cwiczenia/23-testcontainers-napraw/ZADANIE.md) | napraw testy | trudny (Docker) |
| 24 | [Projekt końcowy: wypożyczalnia sprzętu](cwiczenia/24-projekt-koncowy/ZADANIE.md) | napisz od zera | trudny (Docker) |

## Zasady

- Zmieniasz **testy** (`src/test`) i, gdy zadanie tak mówi, `pom.xml` ćwiczenia. Nie zmieniaj kodu w `src/main` (wyjątek: ćwiczenie 10), `check.sh`, `.mutanty/` ani `scripts/`.
- Wymagania z `ZADANIE.md` są częścią zadania (np. „bez `@DirtiesContext`”, „bez `lenient()`”).
- W ćwiczeniach „napraw” najpierw **zrozum, dlaczego** test jest zły: która reguła z teorii jest złamana. Usunięcie asercji albo `@Disabled` to nie naprawa.
- Zobacz każdy nowy test czerwony przynajmniej raz (zepsuj na chwilę kod albo oczekiwaną wartość). Test, który nie potrafi być czerwony, niczego nie sprawdza.
- Po każdym ćwiczeniu odpowiedz na pytania dodatkowe z `ZADANIE.md`.

Wszystkie ćwiczenia naraz (podsumowanie OK/FAIL): `./scripts/check-all.sh` (kilkanaście minut; bez Dockera ćwiczenia 21–24 będą FAIL).
