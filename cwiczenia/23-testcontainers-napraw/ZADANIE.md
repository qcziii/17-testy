# 23. Testcontainers do naprawy: kontenery, porty i wiszący JVM

Poziom: **trudny** · Rodzaj: **napraw testy** · Teoria: [09. Testcontainers](../../teoria/09-testcontainers.md), [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md) · Wymaga: **Docker**

## Uruchomienie

```bash
./cwiczenia/23-testcontainers-napraw/check.sh
```

## Zgłoszenie

> Przenieśliśmy serwis zamówień na Spring Boot 4 i Testcontainers 2. Testy integracyjne skopiowałem ze starego projektu i z README Testcontainers. U mnie `OrderApiTest` przechodził (mam lokalnego Postgresa na 5432), ale na CI nic nie działa, a jak już coś przejdzie, to build wisi jeszcze pół minuty po testach.

Aplikacja (`src/main`) jest dobra. Popsute są **testy i `pom.xml`**. Problemy wychodzą **jeden po drugim**: napraw pierwszy, uruchom ponownie, zobacz następny.

## Zadanie

Napraw `pom.xml` i testy w `src/test` tak, żeby:

1. projekt się budował z Testcontainers 2 (wersje zarządza Spring Boot, nie wpisuj ich ręcznie),
2. testy używały nowej klasy `org.testcontainers.postgresql.PostgreSQLContainer`,
3. obie klasy testowe łączyły się z **bazą z kontenera**, a nie z czymś, co akurat działa na Twoim komputerze,
4. **obie klasy korzystały z jednego kontekstu Springa** (i jednego kontenera),
5. po testach JVM kończyła się od razu (bez „Surefire is going to kill self fork JVM”).

Wszystkie istniejące testy mają zostać (min. 5).

## Jak to jest sprawdzane

- testy przechodzą; kontekst Springa startuje **najwyżej raz**; JVM nie wisi po testach;
- w `src/test` nie ma starej klasy `org.testcontainers.containers.PostgreSQLContainer`, `localhost:5432` ani `@DirtiesContext`;
- `src/main` bez zmian; testy wykrywają **6 mutantów**.

## Wskazówki

- Testcontainers 2 zmienił nazwy artefaktów: `testcontainers-postgresql`, `testcontainers-junit-jupiter`.
- `Mapped port can only be obtained after the container is started`: kto uruchamia kontener z polem `@Container`? Rozszerzenie JUnit, które włącza… jaka adnotacja?
- `Unable to determine Dialect without JDBC metadata` to tylko skutek. Przyczyna jest wyżej w logu testu (`target/surefire-reports/*-output.txt`): poszukaj `Connection to ... refused`.
- Kiedy wszystko już przechodzi, zobacz, ile razy startuje kontekst i dlaczego JVM wisi 30 s. Podpowiedź: każda klasa ma **swój** kontener zatrzymywany po klasie, a konteksty są **cache'owane** do końca JVM i przy zamknięciu robią `drop` schematu (`create-drop`).
- Szukaj wzorca **singleton container**: wspólna klasa bazowa ze `static` kontenerem uruchamianym raz (`static { postgres.start(); }`) i `@ServiceConnection`. Kontener sprząta Ryuk po zakończeniu JVM.

## Pytania dodatkowe

1. Dlaczego test, który u autora przechodził „na localhost:5432”, jest groźny także wtedy, gdy przechodzi? (Pomyśl o `create-drop`.)
2. Dlaczego dwie klasy z identyczną konfiguracją, ale każda z własnym kontenerem, dostają dwa różne konteksty?
3. Czym różni się `@Container` na polu `static` od pola niestatycznego? Kiedy kontener startuje i kiedy się zatrzymuje w obu przypadkach?
4. Czy zmiana `create-drop` na `create` naprawia problem, czy tylko go ukrywa?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`.
