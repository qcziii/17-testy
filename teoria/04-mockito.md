# 04. Mockito

Ćwiczenia: [08](../cwiczenia/08-mockito-od-zera/ZADANIE.md), [09](../cwiczenia/09-mockito-pulapki/ZADANIE.md), [24](../cwiczenia/24-projekt-koncowy/ZADANIE.md).

Test jednostkowy serwisu nie powinien wysyłać maili, łączyć się z bazą ani z bramką płatności. Zależności zastępujemy **atrapami** (test doubles). Mockito tworzy je w locie.

| Atrapa | Co robi | Przykład |
|---|---|---|
| **stub** | zwraca przygotowane odpowiedzi | `when(repo.findById(1L)).thenReturn(Optional.of(order))` |
| **mock** | stub + zapamiętuje wywołania, które potem sprawdzasz | `verify(mailer).send(...)` |
| **spy** | prawdziwy obiekt, w którym podmieniasz wybrane metody | `spy(new ReminderTemplates())` |
| **fake** | prosta działająca implementacja (pisana ręcznie) | `InMemoryOrderRepository` |

W Mockito „mock” i „stub” to ten sam obiekt; różnica jest w tym, czy sprawdzasz wywołania.

## Tworzenie

```java
@ExtendWith(MockitoExtension.class)     // BEZ tego @Mock nic nie robi: pola zostają null
class OrderServiceTest {

    @Mock
    OrderRepository orders;

    @Mock
    PaymentGateway payments;

    OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(orders, payments, Clock.fixed(NOW, ZoneOffset.UTC));
    }
}
```

Bez rozszerzenia: `OrderRepository orders = mock(OrderRepository.class);`.

`@InjectMocks` sam tworzy obiekt i wstrzykuje do niego mocki. Wygodne, ale gdy konstruktor potrzebuje czegoś, co nie jest mockiem (np. `Clock.fixed`, konfiguracja), po cichu wstawia `null` albo wybiera inny konstruktor. **Tworzenie testowanego obiektu ręcznie w `@BeforeEach` jest czytelniejsze.**

## Stubowanie

```java
when(orders.findById(1L)).thenReturn(Optional.of(order));
when(payments.charge(any(), anyLong())).thenThrow(new PaymentDeclinedException());
when(orders.save(any())).thenAnswer(inv -> {               // odpowiedź zależna od argumentu
    Order o = inv.getArgument(0);
    return o.withId(42L);
});
when(rates.rate("EUR")).thenReturn(4.30, 4.35);            // kolejne wywołania: 4.30, potem 4.35
```

Niezastubowana metoda zwraca wartość „pustą”: `null`, `0`, `false`, pustą kolekcję, `Optional.empty()`.

## Weryfikacja wywołań

```java
verify(mailer).send("anna@example.com", "Zamówienie 42 przyjęte");   // dokładnie raz, z tymi argumentami
verify(mailer, times(2)).send(anyString(), anyString());
verify(mailer, never()).send(any(), any());
verify(payments, atLeastOnce()).charge(any(), anyLong());
verifyNoInteractions(mailer);                                      // żadnego wywołania
verifyNoMoreInteractions(orders);                                  // nic poza sprawdzonymi

InOrder inOrder = inOrder(orders, mailer);
inOrder.verify(orders).save(any());
inOrder.verify(mailer).send(any(), any());                         // mail PO zapisie
```

Sprawdzaj wywołania, które są **efektem** działania (wysłany mail, zapis, obciążenie karty). Nie weryfikuj każdego `findById`: test staje się kopią implementacji i pęka przy każdej refaktoryzacji.

## ArgumentCaptor

```java
ArgumentCaptor<Order> saved = ArgumentCaptor.forClass(Order.class);
verify(orders).save(saved.capture());
assertThat(saved.getValue().status()).isEqualTo(PAID);
assertThat(saved.getValue().total()).isEqualTo(1999);
```

Albo pole `@Captor ArgumentCaptor<Order> saved;` (z `MockitoExtension`). Gdy wywołań było kilka: `getAllValues()`.

## Dopasowania argumentów (matchers)

`any()`, `any(Order.class)`, `anyLong()`, `eq(5)`, `argThat(o -> o.total() > 0)`, `startsWith("PL")`, `isNull()`.

**Zasada:** jeśli używasz dopasowania dla jednego argumentu, **wszystkie** argumenty muszą być dopasowaniami:

```java
verify(mailer).send(anyString(), "Witaj");        // InvalidUseOfMatchersException
verify(mailer).send(anyString(), eq("Witaj"));    // dobrze
```

## Ścisłe stubowanie (strict stubs)

`MockitoExtension` domyślnie pilnuje porządku:

- `UnnecessaryStubbingException`: zastubowałeś coś, czego test nie użył. Usuń zbędny stub (zwykle to ślad po kopiuj-wklej albo znak, że test nie testuje tego, co myślisz).
- `PotentialStubbingProblem`: metoda jest zastubowana dla innych argumentów niż te, z którymi kod ją wywołał (np. stub dla `2026-03-10`, a kod pyta o `2026-03-11`). Prawie zawsze to **błąd w teście**.

`lenient()` i `@MockitoSettings(strictness = LENIENT)` wyłączają te sprawdzenia. To zamiatanie pod dywan: najpierw zrozum komunikat.

## Spy

```java
ReminderTemplates templates = spy(new ReminderTemplates());
when(templates.subject(any())).thenReturn("X");      // WYWOŁUJE prawdziwą metodę już przy stubowaniu!
doReturn("X").when(templates).subject(any());        // dobrze: prawdziwa metoda nie jest wołana
```

Na spy (i dla metod `void`) używaj składni `doReturn/doThrow/doNothing().when(obiekt).metoda(...)`.

## Czego nie mockować

- **Wartości i prostych klas** (`String`, rekordy, `LocalDate`, DTO): utwórz prawdziwe.
- **`Clock`**: zamiast mocka `Clock.fixed(Instant.parse("2026-03-10T09:00:00Z"), ZoneId.of("Europe/Warsaw"))`. Mock zegara zwraca `null` z `getZone()`/`instant()` i `LocalDate.now(clock)` wybucha.
- **Klasy testowanej**: jeśli chcesz zamockować połowę testowanego obiektu, to zwykle znak, że klasa robi za dużo.
- **Repozytorium, gdy testujesz zapytanie**: mock repozytorium niczego nie powie o SQL. Do tego test integracyjny ([09](09-testcontainers.md)).

## Pytania sprawdzające

1. Co się stanie z polami `@Mock`, gdy zapomnisz o `@ExtendWith(MockitoExtension.class)`?
2. Czym różni się `when(...).thenReturn(...)` od `doReturn(...).when(...)` i kiedy musisz użyć drugiego?
3. Dlaczego `verify(mailer).send(anyString(), "Witaj")` rzuca wyjątek?
4. Co oznacza `PotentialStubbingProblem` i dlaczego zwykle wskazuje błąd w teście?
5. Do czego służy `ArgumentCaptor`? Podaj przykład, gdzie samo `verify(...).save(any())` nie wystarczy.
6. Dlaczego nie mockujemy `Clock`?
