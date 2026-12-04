# 06. Testy w Spring Boot

Ćwiczenia: [11](../cwiczenia/11-mockmvc-od-zera/ZADANIE.md)–[16](../cwiczenia/16-datajpatest-od-zera/ZADANIE.md), [23](../cwiczenia/23-testcontainers-napraw/ZADANIE.md).

## Rodzaje testów

| Adnotacja | Co startuje | Typowe użycie |
|---|---|---|
| brak (czysty JUnit + Mockito) | nic ze Springa | serwisy, logika |
| `@WebMvcTest(XController.class)` | warstwa web: kontrolery, `@ControllerAdvice`, Jackson, walidacja; **bez** serwisów i bazy | kontroler z `@MockitoBean` serwisu |
| `@DataJpaTest` | JPA: encje, repozytoria, `TestEntityManager`, baza (domyślnie wbudowana), każdy test w transakcji wycofywanej na końcu | zapytania repozytorium |
| `@SpringBootTest` | **cały** kontekst aplikacji | testy integracyjne |
| `@SpringBootTest` + `@AutoConfigureMockMvc` | cały kontekst + `MockMvc` | HTTP → kontroler → serwis → baza |
| `@SpringBootTest(webEnvironment = RANDOM_PORT)` | prawdziwy serwer na losowym porcie | `RestTestClient`, testy przez sieć |

## Spring Boot 4: co się zmieniło

Boot 4 podzielił autokonfigurację na moduły. Testy „slice” też:

| Co | Boot 3 | Boot 4 |
|---|---|---|
| `@WebMvcTest`, `@AutoConfigureMockMvc` | `org.springframework.boot.test.autoconfigure.web.servlet` | `org.springframework.boot.webmvc.test.autoconfigure` (starter `spring-boot-starter-webmvc-test`) |
| `@DataJpaTest` | `...test.autoconfigure.orm.jpa` | `org.springframework.boot.data.jpa.test.autoconfigure` (starter `spring-boot-starter-data-jpa-test`) |
| `TestEntityManager` | `...test.autoconfigure.orm.jpa` | `org.springframework.boot.jpa.test.autoconfigure` |
| `@MockBean`, `@SpyBean` | `org.springframework.boot.test.mock.mockito` | **usunięte**. Zamiast nich `@MockitoBean`, `@MockitoSpyBean` z `org.springframework.test.context.bean.override.mockito` (Spring Framework) |
| `TestRestTemplate` | w `spring-boot-starter-test` | `RestTestClient` (`@AutoConfigureRestTestClient`) |

Kod skopiowany ze starego projektu nie skompiluje się, dopóki nie poprawisz importów i zależności (ćwiczenie 12).

## @MockitoBean

```java
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean               // mock Mockito wstawiony do kontekstu ZAMIAST prawdziwego beana
    BookService service;
}
```

Mock jest resetowany po każdym teście. `@MockitoBean` można też położyć na klasie bazowej albo w polu klasy `@TestConfiguration`.

## Cache kontekstu

Start kontekstu Springa trwa sekundy. Spring **cache'uje** kontekst i używa go ponownie w kolejnych klasach testowych, **jeśli konfiguracja jest identyczna**. Klucz cache tworzą m.in.:

- klasy konfiguracji i rodzaj testu (`@SpringBootTest`, `@WebMvcTest(...)` z listą kontrolerów),
- `properties = ...`, `@TestPropertySource`, `@ActiveProfiles`,
- **zestaw `@MockitoBean`/`@MockitoSpyBean`** (inny mock = inny kontekst!),
- `@DynamicPropertySource` (inne wartości = inny kontekst), `@Import`, `@AutoConfigureMockMvc`.

`@DirtiesContext` wyrzuca kontekst z cache: następna klasa buduje go od nowa. Bywa potrzebne, ale zwykle maskuje problem (wspólne dane w bazie, singleton ze stanem).

Jak policzyć starty: w logu testów każdy start to linia `Started XxxApplication in 2.345 seconds`. Gdy masz kilka klas testów integracyjnych, zrób **wspólną klasę bazową** z jedną konfiguracją i jednym zestawem mocków (ćwiczenie 15).

Spring trzyma w cache do 32 kontekstów; zamyka je dopiero na końcu JVM. To ważne przy Testcontainers ([09](09-testcontainers.md)).

## Dane w bazie między testami

Kontekst (i baza H2 w pamięci) żyje przez wiele klas testowych. Dane z jednego testu widać w następnym. Możliwości:

1. **`@Transactional` na klasie testowej**: każdy test w transakcji wycofywanej na końcu. Wygodne, ale:
   - cały test to **jedna** transakcja: nie zobaczysz `LazyInitializationException`, braku `@Transactional` w serwisie ani tego, że zmiana nie została zapisana (ćwiczenie 14);
   - **nie działa** z `RANDOM_PORT`: żądanie HTTP obsługuje inny wątek z własną transakcją, która się zatwierdza.
2. **Sprzątanie** w `@BeforeEach` (`repository.deleteAll()`, `JdbcTemplate`, skrypt `@Sql`). Każde wywołanie serwisu ma wtedy swoją transakcję, jak na produkcji.
3. **Unikalne dane** w każdym teście (np. losowy e-mail): testy nie przeszkadzają sobie nawet bez sprzątania.

Sprzątaj **przed** testem (`@BeforeEach`), a nie tylko po nim: test, który padł w połowie, nie zostawi wtedy bałaganu następnemu.

## Gdy kontekst nie wstaje

Wszystkie testy klasy padają z `Failed to load ApplicationContext`. Prawdziwa przyczyna jest na **końcu** łańcucha `Caused by:` (`check.sh` w tym repo wypisuje ją sam). Czasem i ona jest tylko skutkiem: np. `Unable to determine Dialect` oznacza, że Hibernate nie połączył się z bazą; szczegóły (`Connection refused`) są wcześniej w logu testu: `target/surefire-reports/<klasa>-output.txt`.

## Pytania sprawdzające

1. Co startuje `@WebMvcTest`, a czego nie? Skąd w nim biorą się serwisy?
2. Czym zastąpisz `@MockBean` w Spring Boot 4 i w jakim pakiecie go znajdziesz?
3. Dlaczego dwie klasy z różnymi `@MockitoBean` startują dwa konteksty?
4. Dlaczego `@Transactional` na teście może ukryć brak `@Transactional` w serwisie?
5. Dlaczego `@Transactional` nie wycofa danych w teście z `RANDOM_PORT`?
6. Gdzie szukasz przyczyny `Failed to load ApplicationContext`?
