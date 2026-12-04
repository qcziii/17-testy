# 08. Groovy i Spock

Ćwiczenia: [17](../cwiczenia/17-spock-pierwsza-specyfikacja/ZADANIE.md)–[20](../cwiczenia/20-spock-i-spring/ZADANIE.md), [24](../cwiczenia/24-projekt-koncowy/ZADANIE.md).

**Spock** to framework testowy pisany w **Groovym**. Testuje kod Javy (i Groovy). Działa na platformie JUnit, więc Maven i IntelliJ uruchamiają go jak zwykłe testy. Zalety: czytelna struktura `given/when/then`, tabele danych, wbudowane mocki z wygodną składnią i świetne komunikaty błędów.

## Ustawienie w Mavenie

```xml
<dependency>
    <groupId>org.spockframework</groupId>
    <artifactId>spock-core</artifactId>           <!-- wersja z spock-bom w pom.xml nadrzędnym -->
    <scope>test</scope>
</dependency>
<!-- + spock-spring do testów ze Springiem -->

<plugin>
    <groupId>org.codehaus.gmavenplus</groupId>
    <artifactId>gmavenplus-plugin</artifactId>    <!-- kompiluje src/test/groovy -->
</plugin>
```

Specyfikacje leżą w `src/test/groovy/...` i kończą się na `Spec` (w tym repo Surefire szuka `*Spec`). Wersja Spocka musi pasować do wersji Groovy (`2.5-groovy-5.0`).

## Groovy w pigułce

```groovy
def name = "Anna"                       // typ dynamiczny; średniki opcjonalne
String city = 'Kraków'                  // '...' zwykły napis, "..." GString z ${}
println "Cześć ${name}, $city"
def list = [1, 2, 3]                    // ArrayList
def map = [PL: 3, DE: 5]                // LinkedHashMap; map.PL == 3
list.each { println it }                // domknięcie (closure), it = parametr
def even = list.findAll { it % 2 == 0 } // filter
def squares = list.collect { it * it }  // map
a == b                                  // to jest equals()! (identyczność: a.is(b))
new Order(customer: 'anna', total: 100) // konstruktor z nazwanymi argumentami (dla klas z setterami)
1000G                                   // BigDecimal; 1000L long
```

Groovy jest „wyrozumiały”: wywołuje metody dynamicznie, a nazwy z literówką wykryje dopiero w czasie wykonania.

## Specyfikacja

```groovy
import spock.lang.Specification
import spock.lang.Subject

class ParcelPriceCalculatorSpec extends Specification {

    @Subject
    def calculator = new ParcelPriceCalculator()      // nowa instancja dla każdej metody (jak w JUnit)

    def "przesyłka do 1 kg kosztuje 12 zł"() {          // nazwa metody = zdanie
        given: "paczka 800 g"
        def parcel = new Parcel(800, false)

        when:
        def cost = calculator.cost(parcel)

        then:
        cost == 1200                                     // każda linia w then/expect to asercja
    }

    def "waga ujemna: wyjątek"() {
        when:
        calculator.cost(new Parcel(-1, false))

        then:
        def e = thrown(IllegalArgumentException)
        e.message.contains('waga')
    }
}
```

| Blok | Znaczenie |
|---|---|
| `given:` (`setup:`) | przygotowanie |
| `when:` | testowane działanie |
| `then:` | asercje i interakcje z mockami; `thrown(X)` |
| `expect:` | `when` + `then` w jednym, dla prostych wyrażeń |
| `where:` | tabela danych |
| `cleanup:` | sprzątanie |
| `and:` | podział dłuższego bloku |

Metody cyklu życia: `def setup()`, `def cleanup()`, `def setupSpec()`, `def cleanupSpec()`. Wspólne pole dla całej specyfikacji: `@Shared`.

## Asercje niejawne: gdzie działają, a gdzie nie

W `then:` i `expect:` **każde wyrażenie logiczne najwyższego poziomu** jest asercją. Komunikat (power assert) pokazuje wartości wszystkich części wyrażenia:

```
cost == 1200
|    |
1500 false
```

Ale **nie** jest asercją:

- wyrażenie wewnątrz domknięcia: `list.each { it > 0 }` niczego nie sprawdza → `list.every { it > 0 }` albo `assert` w środku,
- linia w metodzie pomocniczej: `void checkOrder(o) { o.total == 100 }` → potrzebny jawny `assert`,
- przypisanie: `then: result = 'X'` to **błąd kompilacji** Spocka („Expected a condition, but found an assignment”) → `result == 'X'`.

## Tabele danych

```groovy
def "koszt #weight g, ekspres: #express = #expected gr"() {
    expect:
    calculator.cost(new Parcel(weight, express)) == expected

    where:
    weight | express || expected
    1      | false   || 1200
    1000   | false   || 1200
    1001   | false   || 1800
    1001   | true    || 3300
}
```

Każdy wiersz to osobny przypadek w raporcie; `#zmienna` w nazwie wstawia wartość. `||` oddziela wejście od wyniku (tylko wizualnie).

## Mocki i interakcje

```groovy
def repository = Mock(AccountRepository)      // mock: liczy wywołania i może odpowiadać
def mailer = Mock(Mailer)
def clock = Stub(TimeProvider)             // stub: tylko odpowiedzi
def templates = Spy(MailTemplates)         // spy: prawdziwy obiekt

def service = new SignupService(repository, mailer)

def "rejestracja zapisuje użytkownika i wysyła mail"() {
    given:
    repository.existsByEmail('anna@example.com') >> false          // stub: >> wartość

    when:
    service.register('anna@example.com')

    then:
    1 * repository.save({ it.email == 'anna@example.com' }) >> new Account(1L, 'anna@example.com')
    1 * mailer.send('anna@example.com', _)                          // _ = dowolny argument
    0 * mailer.sendAlert(*_)                                        // *_ = dowolna lista argumentów
}
```

| Składnia | Znaczenie |
|---|---|
| `1 * mock.metoda(arg)` | dokładnie jedno wywołanie |
| `(1.._) * ...`, `0 * ...`, `_ * ...` | co najmniej raz, nigdy, dowolnie |
| `_`, `_ as String`, `!null`, `{ it > 0 }` | dopasowania argumentów |
| `>> wartość`, `>>> [a, b]`, `>> { throw new X() }` | odpowiedź, kolejne odpowiedzi, kod |
| `0 * _` | żadnych innych wywołań na żadnym mocku |

**Pułapka:** jeśli to samo wywołanie stubujesz w `given:` (`repository.save(_) >> user`) i liczysz w `then:` (`1 * repository.save(_)`), to interakcja z `then:` **wygrywa** i zwraca domyślne `null`: stub z `given:` jest ignorowany. Stubuj i licz w **jednym** miejscu: `1 * repository.save(_) >> user` w `then:`.

## Spock i Spring

```groovy
@WebMvcTest(TicketController)
class TicketControllerSpec extends Specification {

    @Autowired
    MockMvc mvc

    @SpringBean                                // jak @MockitoBean, ale mock Spocka
    TicketService service = Mock()

    def "GET zwraca rezerwację"() {
        given:
        service.find(7) >> new Ticket(7, 'anna')

        expect:
        mvc.perform(get('/api/tickets/7'))
           .andExpect(status().isOk())
    }
}
```

Potrzebny `spock-spring`. Klasa mockowana przez `@SpringBean` musi być `public`. Do czytania JSON-a w Groovym: `new JsonSlurper().parseText(json)` (moduł `groovy-json`).

## Pytania sprawdzające

1. Gdzie w specyfikacji linia `x == 5` jest asercją, a gdzie nie?
2. Dlaczego `list.each { it.price > 0 }` w `then:` niczego nie sprawdza? Jak to poprawić?
3. Co oznacza `1 * mailer.send(_, _)`, a co `mailer.send(_, _) >> true`?
4. Co się stanie, gdy stub z `given:` i interakcja z `then:` dotyczą tego samego wywołania?
5. Jak zapisać 6 przypadków testowych jednej metody w Spocku?
6. Czym różni się `@SpringBean` od `@MockitoBean`?
