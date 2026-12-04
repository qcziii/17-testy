# 09. Testcontainers

Ćwiczenia: [21](../cwiczenia/21-testcontainers-od-zera/ZADANIE.md)–[24](../cwiczenia/24-projekt-koncowy/ZADANIE.md). Wymaga **Dockera** (Docker Desktop na Windows/macOS).

## Po co

Testy repozytorium na H2 „w trybie PostgreSQL” są szybkie, ale testują **inną bazę**. H2 nie zna wielu rzeczy z PostgreSQL (`INSERT ... ON CONFLICT DO UPDATE`, `ILIKE`, `jsonb`, wiele funkcji, typów i zachowań blokad), a w drugą stronę: H2 przepuszcza zapytania, które PostgreSQL odrzuci. Kończy się to tak, że testy są zielone, a produkcja leży, albo testy są czerwone, a produkcja działa (ćwiczenie 22).

**Testcontainers** to biblioteka, która z testu uruchamia prawdziwą usługę w kontenerze Dockera (PostgreSQL, Kafka, Redis, RabbitMQ…), na **losowym porcie**, i sprząta po testach.

## Zależności (Testcontainers 2 + Spring Boot 4)

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-testcontainers</artifactId>   <!-- @ServiceConnection -->
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers-postgresql</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers-junit-jupiter</artifactId> <!-- @Testcontainers, @Container -->
    <scope>test</scope>
</dependency>
```

Wersje zarządza Spring Boot. Testcontainers 2 zmienił nazwy: artefakty mają prefiks `testcontainers-` (stare `org.testcontainers:postgresql` i `org.testcontainers:junit-jupiter` nie mają wersji w BOM Boota 4: „dependency.version is missing”), a klasy kontenerów są w pakietach modułów: `org.testcontainers.postgresql.PostgreSQLContainer` (stara `org.testcontainers.containers.PostgreSQLContainer` jest przestarzała).

## Test z kontenerem

```java
@SpringBootTest
@Testcontainers                                        // rozszerzenie JUnit: startuje/zatrzymuje pola @Container
class StockRepositoryTest {

    @Container                                         // static: jeden kontener na KLASĘ
    @ServiceConnection                                 // Spring Boot sam ustawi url, user, hasło
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    StockRepository stock;

    @BeforeEach
    void clean() {
        stock.deleteAll();                             // baza żyje przez całą klasę
    }
}
```

Co się dzieje:

1. Rozszerzenie `@Testcontainers` przed testami klasy uruchamia kontener: pobiera obraz (pierwszy raz), startuje go, czeka, aż baza przyjmuje połączenia.
2. PostgreSQL w kontenerze słucha na 5432, ale na Twoim komputerze dostaje **losowy** port (np. 52817). Adres daje `postgres.getJdbcUrl()`.
3. `@ServiceConnection` przekazuje te dane do Springa przed startem kontekstu.
4. Po testach klasy rozszerzenie zatrzymuje kontener. Gdyby JVM padła, kontener usunie **Ryuk** (pomocniczy kontener Testcontainers, który sprząta po zakończeniu procesu).

Pole **niestatyczne** z `@Container` = nowy kontener dla **każdego testu**. Zwykle za wolne.

Bez `@Testcontainers` pole `@Container` nic nie znaczy, kontener nie wystartuje, a Spring przy pytaniu o adres dostanie `IllegalStateException: Mapped port can only be obtained after the container is started`.

## @ServiceConnection czy @DynamicPropertySource

```java
@DynamicPropertySource
static void datasource(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);       // referencja do metody: wartość
    registry.add("spring.datasource.username", postgres::getUsername); // pobrana, gdy kontener już działa
    registry.add("spring.datasource.password", postgres::getPassword);
}
```

`@DynamicPropertySource` działa dla dowolnych właściwości (np. adres własnego serwisu w kontenerze). `@ServiceConnection` jest krótsze dla usług, które Spring Boot zna (bazy JDBC, Redis, Kafka, RabbitMQ, Mongo…). **Nigdy** nie wpisuj na sztywno `localhost:5432`: test połączy się z czymkolwiek, co akurat tam działa (albo z niczym na CI).

Uwaga: dla bazy z `@ServiceConnection` Spring Boot nie uważa jej za „wbudowaną”, więc `spring.jpa.hibernate.ddl-auto` ma domyślnie `none` (dla H2 było `create-drop`). Tabele musisz utworzyć sam: `schema.sql` + `spring.sql.init.mode=always`, Flyway/Liquibase albo jawne `ddl-auto`.

## Jeden kontener dla wielu klas: singleton container

Gdy każda klasa testowa ma własny `static @Container`:

- każda klasa startuje **swój** kontener (kilka sekund),
- każda dostaje **inny** kontekst Springa (inny adres bazy = inna konfiguracja = inny klucz cache),
- konteksty są cache'owane do końca JVM, a kontener zatrzymuje się po swojej klasie. Na końcu Spring zamyka konteksty i próbuje rozmawiać z bazą, której już nie ma (np. `ddl-auto: create-drop` robi `drop`). Pula połączeń próbuje się łączyć, JVM wisi, a Surefire po 30 s ją zabija: `Surefire is going to kill self fork JVM` (ćwiczenie 23).

Rozwiązanie: **jeden kontener na całą JVM**, uruchamiany ręcznie, we wspólnej klasie bazowej:

```java
@SpringBootTest
@AutoConfigureMockMvc
abstract class PostgresIntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    static {
        postgres.start();               // raz, przy pierwszym użyciu klasy; bez @Testcontainers/@Container
    }
}

class OrderRepositoryTest extends PostgresIntegrationTest { ... }
class OrderApiTest extends PostgresIntegrationTest { ... }
```

Kontener żyje do końca JVM (sprząta go Ryuk), wszystkie klasy mają tę samą konfigurację, więc jeden kontekst. Sprzątaj dane w `@BeforeEach`.

## Inne przydatne rzeczy

- Obraz z wersją, taką jak na produkcji: `postgres:17-alpine`, a nie `latest`.
- Skrypt startowy: `new PostgreSQLContainer("postgres:17-alpine").withInitScript("init.sql")`.
- Logi kontenera: `postgres.getLogs()`.
- Bez Dockera testy z kontenerem padają już przy starcie (`Could not find a valid Docker environment`). `check.sh` sprawdza to na początku.
- `@Testcontainers(disabledWithoutDocker = true)` pomija testy, gdy Dockera nie ma. Wygodne lokalnie, groźne na CI: pominięty test to nie zielony test.
- Na CI (GitHub Actions `ubuntu-latest`) Docker jest dostępny od ręki.

## Pytania sprawdzające

1. Podaj trzy różnice między H2 w trybie PostgreSQL a prawdziwym PostgreSQL.
2. Co robi `@Testcontainers`, a co `@Container`? Co się stanie bez pierwszej adnotacji?
3. Dlaczego kontener jest na losowym porcie? Skąd Spring zna ten port?
4. Czym różni się pole kontenera `static` od niestatycznego?
5. Dlaczego dwie klasy z własnymi kontenerami dostają dwa konteksty Springa i jak to naprawić?
6. Co to jest Ryuk?
