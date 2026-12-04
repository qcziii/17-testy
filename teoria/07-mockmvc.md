# 07. MockMvc: testy REST bez serwera

Ćwiczenia: [11](../cwiczenia/11-mockmvc-od-zera/ZADANIE.md), [12](../cwiczenia/12-mockmvc-po-migracji/ZADANIE.md), [13](../cwiczenia/13-springboottest-od-zera/ZADANIE.md), [20](../cwiczenia/20-spock-i-spring/ZADANIE.md), [24](../cwiczenia/24-projekt-koncowy/ZADANIE.md).

`MockMvc` wysyła „udawane” żądania HTTP prosto do `DispatcherServlet`. Bez portu i bez sieci, ale z całą maszynerią Spring MVC: mapowaniem URL, konwersją JSON (Jackson), walidacją `@Valid`, `@ControllerAdvice`, statusami.

Skąd go wziąć:

- `@WebMvcTest(BookController.class)`: tylko warstwa web, serwis jako `@MockitoBean`,
- `@SpringBootTest` + `@AutoConfigureMockMvc`: cała aplikacja (z bazą).

## Żądanie

```java
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

mvc.perform(get("/api/books/{id}", 7))
        .andExpect(status().isOk());

mvc.perform(get("/api/books").param("author", "Prus").param("page", "0"));

mvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)          // bez tego: 415 Unsupported Media Type
                .content("""
                        {"title": "Lalka", "author": "Prus", "year": 1890}
                        """))
        .andDo(print())                                           // wypisz żądanie i odpowiedź (debug)
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/books/7"));
```

Bloki tekstowe `"""` (Java 15+) to najwygodniejszy sposób na JSON w teście.

## Sprawdzanie odpowiedzi

```java
.andExpect(status().isNotFound())                          // isOk, isCreated, isNoContent, isBadRequest, isConflict...
.andExpect(status().is(422))                               // dowolny kod
.andExpect(content().contentType(MediaType.APPLICATION_JSON))
.andExpect(jsonPath("$.title").value("Lalka"))
.andExpect(jsonPath("$.id").isNumber())
.andExpect(jsonPath("$.length()").value(2))                // liczba elementów tablicy
.andExpect(jsonPath("$[0].author").value("Prus"))
.andExpect(jsonPath("$[*].title", contains("Lalka", "Potop")))   // Hamcrest
.andExpect(jsonPath("$.errors.title").exists())
.andExpect(jsonPath("$.internalNote").doesNotExist());
```

Pułapki:

- `jsonPath("$.id").value("1")`: w JSON-ie `id` jest liczbą `1`, a nie napisem `"1"`. Porównuj z `1` (albo `1L`, gdy pole jest `long`).
- `content().string("{\"id\":1,...}")` porównuje **cały** JSON jako napis: kolejność pól, spacje, format liczb i dat. Pęka przy każdej nieistotnej zmianie. Sprawdzaj wybrane pola `jsonPath`, a całość, jeśli musisz, `content().json(oczekiwany)` (porównanie strukturalne, domyślnie „lenient”: ignoruje kolejność pól i dodatkowe pola).
- Liczby: `42.50` w `BigDecimal` może wyjść jako `42.5`. `jsonPath(...).value(42.5)` porównuje liczby.

## Odczyt odpowiedzi do zmiennej

```java
String json = mvc.perform(post("/api/orders")...)
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString();
Integer id = JsonPath.read(json, "$.id");                // com.jayway.jsonpath.JsonPath
mvc.perform(get("/api/orders/{id}", id)).andExpect(status().isOk());
```

## Co sprawdzać w teście kontrolera

- **Status** dla każdej ścieżki: sukces, brak zasobu (404), konflikt (409), błędne dane (400/422).
- **Kształt odpowiedzi**: kluczowe pola, brak pól wewnętrznych.
- **Walidację**: niepoprawne dane dają 400 i serwis **nie jest wołany** (`verifyNoInteractions(service)`).
- **Co dostał serwis** (w `@WebMvcTest`): `verify(service).create(new BookRequest("Lalka", "Prus", 1890))` albo `ArgumentCaptor`.

Nie sprawdzaj w teście kontrolera logiki biznesowej: tę testuje test serwisu.

## Test przez prawdziwy port: RestTestClient

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class TaskHttpTest {

    @Autowired
    RestTestClient client;

    @Test
    void create() {
        client.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"title\": \"Zadzwonić do mamy\"}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.title").isEqualTo("Zadzwonić do mamy");
    }
}
```

`RestTestClient` (Spring Framework 7) zastępuje `TestRestTemplate`. Żądanie idzie przez sieć do serwera w **innym wątku**, więc `@Transactional` na teście go nie obejmuje ([06](06-testy-w-spring-boot.md)).

## Pytania sprawdzające

1. Czym różni się MockMvc od testu z `RANDOM_PORT`? Co jest prawdziwe w każdym z nich?
2. Co zwróci aplikacja na `POST` z JSON-em bez nagłówka `Content-Type`?
3. Dlaczego `content().string(...)` z całym JSON-em to kruchy test? Czym go zastąpić?
4. Jak sprawdzić, że niepoprawne dane nie dotarły do serwisu?
5. Jak sprawdzić liczbę elementów tablicy w odpowiedzi?
