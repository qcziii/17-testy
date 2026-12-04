# 20. Spock i Spring: test kontrolera

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [08. Groovy i Spock](../../teoria/08-groovy-i-spock.md) (Spock ze Springiem), [07. MockMvc](../../teoria/07-mockmvc.md)

## Uruchomienie

```bash
./cwiczenia/20-spock-i-spring/check.sh
```

## Zadanie

Rezerwacja biletów na wydarzenia (Spring Boot 4). Napisz test kontrolera `ReservationController` **w Spocku**: `src/test/groovy/pl/kurs/testing/ReservationControllerSpec.groovy` z `@WebMvcTest`, `MockMvc` i serwisem zastąpionym mockiem Spocka przez `@SpringBean`.

Kontrakt API:

| Żądanie | Odpowiedź |
|---|---|
| `POST /api/events/{eventId}/reservations` `{"seats": 2}` | **201**, `{"id":..,"eventId":5,"seats":2}`; serwis wołany jako `reserve(5, 2)` |
| `seats` mniejsze niż 1 albo większe niż **6** | **400**, serwis **nie** jest wołany |
| serwis rzuca `SoldOutException` | **409** |
| `GET /api/events/{eventId}/seats` | 200, `{"eventId":5,"available":42}` (liczba z `availableSeats(5)`) |

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **6 mutantów**. Wymagane: `extends Specification`, `@WebMvcTest`, `@SpringBean`, bez Mockito i JUnit. Kodu w `src/main` nie zmieniasz.

## Wskazówki

```groovy
@WebMvcTest(ReservationController)
class ReservationControllerSpec extends Specification {

    @Autowired
    MockMvc mockMvc

    @SpringBean
    ReservationService reservationService = Mock()

    def "rezerwacja 2 miejsc: 201"() {
        when:
        def response = mockMvc.perform(post('/api/events/5/reservations')
                .contentType(MediaType.APPLICATION_JSON)
                .content('{"seats": 2}'))

        then:
        1 * reservationService.reserve(5, 2) >> new Reservation(10, 5, 2)
        response.andExpect(status().isCreated())
    }
}
```

- `@SpringBean` (z `org.spockframework.spring`, zależność `spock-spring`) to odpowiednik `@MockitoBean`: wstawia mock Spocka do kontekstu Springa.
- Wynik `perform` możesz sprawdzać „po springowemu” (`andExpect(...)`) albo po spockowemu: `def body = new groovy.json.JsonSlurper().parseText(response.andReturn().response.contentAsString)` i `body.seats == 2`.
- Dane brzegowe walidacji (0, 1, 6, 7) to dobre miejsce na `where:`.
- Mockowana klasa musi być publiczna, z publicznymi metodami (Spock tworzy jej podklasę).

## Pytania dodatkowe

1. Czym `@SpringBean` różni się od zwykłego pola `def service = Mock(...)` w specyfikacji?
2. Co daje Spock w testach Springa w porównaniu z JUnit + Mockito? Co jest trudniejsze?
3. Dlaczego interakcja `1 * reservationService.reserve(5, 2)` wykrywa mutanta, który zawsze rezerwuje wydarzenie 1?
4. Gdzie w projekcie trzymać testy Groovy i jak Maven je kompiluje (`gmavenplus-plugin`)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
