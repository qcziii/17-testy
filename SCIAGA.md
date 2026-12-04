# Ściąga: testy w Javie i Spring Boot 4

## JUnit 6 (Jupiter)

```java
@Test @DisplayName("opis po polsku") void name() { }
@BeforeEach / @AfterEach / @BeforeAll (static) / @AfterAll (static) / @Nested / @Disabled / @Timeout(2)
@TempDir Path dir;                                         // katalog tymczasowy dla testu

@ParameterizedTest(name = "{0} → {1}")
@CsvSource({"1, 1000", "'', 0"})                           // '' = pusty napis, puste pole = null
@ValueSource(ints = {1, 2}) / @MethodSource("dane") / @EnumSource(X.class) / @NullAndEmptySource
```

Surefire uruchamia klasy `*Test`, `*Tests`, `Test*`, `*TestCase` (tu także `*Spec`). `@org.junit.Test` (JUnit 4) = test nieuruchamiany.

## AssertJ

```java
assertThat(x).isEqualTo(5).isNotNull();                    // samo assertThat(x); NICZEGO nie sprawdza
assertThat(bigDecimal).isEqualByComparingTo("2.5");        // bez skali
assertThat(d).isCloseTo(0.3, within(1e-9));
assertThat(list).containsExactly(a, b) / containsExactlyInAnyOrder(...) / hasSize(2) / isEmpty();
assertThat(list).extracting(Book::title).containsExactly("Lalka");
assertThat(list).extracting(Book::title, Book::year).containsExactly(tuple("Lalka", 1890));
assertThat(optional).contains(v) / isEmpty();
assertThatThrownBy(() -> kod()).isInstanceOf(X.class).hasMessageContaining("...");
assertThat(actual).usingRecursiveComparison().ignoringFields("id").isEqualTo(expected);
```

## Mockito

```java
@ExtendWith(MockitoExtension.class)                         // bez tego @Mock = null
@Mock Repo repo;   @Captor ArgumentCaptor<Order> captor;
when(repo.find(1L)).thenReturn(Optional.of(o)) / .thenThrow(new X()) / .thenAnswer(inv -> inv.getArgument(0));
doReturn(v).when(spy).metoda();   doThrow(new X()).when(mock).voidMetoda();
verify(mock).save(o);  verify(mock, times(2)).m(any());  verify(mock, never()).m(any());
verifyNoInteractions(mock);  inOrder(a, b).verify(a).x();
verify(repo).save(captor.capture());  captor.getValue();
any(), anyLong(), eq(5), argThat(x -> ...)                  // matcher dla jednego = matchery dla wszystkich
```

`UnnecessaryStubbingException` = zbędny stub. `PotentialStubbingProblem` = stub na inne argumenty niż wywołanie. Nie mockuj `Clock` (`Clock.fixed(...)`), wartości ani testowanej klasy.

## Spring Boot 4: testy

| Potrzebuję | Użyj | Import / starter |
|---|---|---|
| kontroler z atrapą serwisu | `@WebMvcTest(X.class)` + `@MockitoBean` | `org.springframework.boot.webmvc.test.autoconfigure` / `spring-boot-starter-webmvc-test` |
| repozytorium JPA | `@DataJpaTest` (+ `TestEntityManager`) | `org.springframework.boot.data.jpa.test.autoconfigure` / `spring-boot-starter-data-jpa-test` |
| całość | `@SpringBootTest` (+ `@AutoConfigureMockMvc`) | `spring-boot-starter-test` |
| prawdziwy port | `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@AutoConfigureRestTestClient` + `RestTestClient` | `org.springframework.boot.resttestclient.autoconfigure` |
| mock beana | `@MockitoBean` / `@MockitoSpyBean` (`@MockBean` usunięte) | `org.springframework.test.context.bean.override.mockito` |

- Kontekst cache'owany wg konfiguracji: inne `properties`, profil, zestaw `@MockitoBean`, `@DynamicPropertySource` = nowy kontekst. Wspólna klasa bazowa = jeden kontekst.
- `@DirtiesContext` = wyrzuć kontekst z cache (wolno!).
- `@Transactional` na teście: rollback po teście, ale ukrywa brak transakcji w kodzie i **nie działa** z `RANDOM_PORT`. Alternatywa: `deleteAll()` w `@BeforeEach`.
- Przyczyna `Failed to load ApplicationContext`: ostatnie `Caused by` + `target/surefire-reports/*-output.txt`.

## MockMvc

```java
mvc.perform(post("/api/x").contentType(MediaType.APPLICATION_JSON).content("""
        {"a": 1}
        """))                                               // bez contentType: 415
   .andDo(print())
   .andExpect(status().isCreated())
   .andExpect(jsonPath("$.id").value(1))                    // liczba, nie "1"
   .andExpect(jsonPath("$.length()").value(2))
   .andExpect(jsonPath("$.secret").doesNotExist());
```

## Spock

```groovy
class XSpec extends Specification {
    def calc = new Calc()

    def "suma #a + #b = #c"() {
        expect: calc.add(a, b) == c
        where:
        a | b || c
        1 | 2 || 3
    }

    def "wyjątek"() {
        when: calc.div(1, 0)
        then: thrown(ArithmeticException)
    }

    def "interakcje"() {
        given: def repo = Mock(Repo)
        when:  new Service(repo).save('x')
        then:  1 * repo.save({ it.name == 'x' }) >> saved   // licz i stubuj w JEDNYM miejscu
               0 * _
    }
}
```

Asercje niejawne tylko na najwyższym poziomie `then:`/`expect:`. W `each {}` i w metodach pomocniczych: `assert`. `@SpringBean Service s = Mock()` (spock-spring).

## Testcontainers 2

```java
@SpringBootTest
@Testcontainers
class XTest {
    @Container @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");
}
```

- Artefakty: `testcontainers-postgresql`, `testcontainers-junit-jupiter`, `spring-boot-testcontainers`. Klasa: `org.testcontainers.postgresql.PostgreSQLContainer`.
- Bez `@Testcontainers`: „Mapped port can only be obtained after the container is started”.
- Kilka klas: **singleton container** (klasa bazowa, `static { postgres.start(); }`, bez `@Container`). Inaczej: kilka kontekstów i wiszący JVM („Surefire is going to kill self fork JVM”).
- `@ServiceConnection` → `ddl-auto` domyślnie `none`: schemat ze `schema.sql`/Flyway albo jawnie.
- Nigdy `localhost:5432` na sztywno.

## „U mnie działa”

```bash
mvn test -DargLine="-Duser.timezone=Pacific/Kiritimati -Duser.language=en -Duser.country=US"
mvn test -Dsurefire.runOrder=reversealphabetical \
         -Djunit.jupiter.testmethod.order.default='org.junit.jupiter.api.MethodOrderer$Random'
```

`Clock` wstrzykiwany, jawny `Locale`, `Path.of`/`@TempDir`, dane testowe niezmienne (`List.of`), każdy test przygotowuje i sprząta swoje dane.
