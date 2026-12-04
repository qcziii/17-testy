# 21. Testcontainers od zera: magazyn na PostgreSQL

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [09. Testcontainers](../../teoria/09-testcontainers.md) · Wymaga: **Docker**

## Uruchomienie

```bash
./cwiczenia/21-testcontainers-od-zera/check.sh
```

Docker Desktop musi być uruchomiony. Pierwsze uruchomienie pobiera obraz `postgres:17-alpine` (ok. 100 MB).

## Zadanie

`StockRepository` (stany magazynowe) używa SQL **specyficznego dla PostgreSQL**: `INSERT ... ON CONFLICT DO UPDATE` i `ILIKE`. Na H2 tego nie przetestujesz uczciwie. Napisz test integracyjny `src/test/java/pl/kurs/testing/StockRepositoryTest.java`, który uruchamia **prawdziwego PostgreSQL w kontenerze Dockera** (Testcontainers) i łączy z nim aplikację.

Specyfikacja `StockRepository`:

| Metoda | Zachowanie |
|---|---|
| `add(sku, n)` | nowy SKU: stan `n`; istniejący: stan **zwiększa się** o `n` |
| `remove(sku, n)` | zdejmuje `n` ze stanu i zwraca `true`; za mało towaru albo nieznany SKU: `false` i **stan bez zmian**; można zdjąć cały stan (do 0) |
| `quantity(sku)` | stan albo pusty `Optional` |
| `lowStock(prog)` | produkty ze stanem `<= prog` (**włącznie**), od najmniejszego stanu, przy równym stanie po SKU |
| `search(fragment)` | SKU zawierające fragment, **wielkość liter bez znaczenia**, alfabetycznie |

Tabela powstaje ze `schema.sql` przy starcie aplikacji.

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **6 mutantów**. Wymagane: `PostgreSQLContainer` i `@ServiceConnection` (albo `@DynamicPropertySource`). Kodu w `src/main` nie zmieniasz.

## Wskazówki

```java
@SpringBootTest
@Testcontainers
class StockRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    StockRepository stock;

    @BeforeEach
    void clean() {
        stock.deleteAll();
    }
}
```

- Testcontainers 2: klasa `org.testcontainers.postgresql.PostgreSQLContainer` (artefakt `testcontainers-postgresql`), adnotacje `@Testcontainers`/`@Container` z `org.testcontainers.junit.jupiter`.
- `@ServiceConnection` (`spring-boot-testcontainers`) sam ustawia `spring.datasource.url`, użytkownika i hasło na dane kontenera. Bez niego: `@DynamicPropertySource`.
- Pole kontenera ma być `static`: jeden kontener na klasę testową, a nie na każdy test.
- Sprzątaj tabelę przed każdym testem (`deleteAll`): baza w kontenerze żyje przez wszystkie testy klasy.

## Pytania dodatkowe

1. Dlaczego test na H2 „w trybie PostgreSQL” to nie to samo, co test na PostgreSQL?
2. Co robi Testcontainers krok po kroku (obraz, kontener, losowy port, Ryuk)? Co się dzieje z kontenerem po testach?
3. Czym się różni `@ServiceConnection` od `@DynamicPropertySource`?
4. Jak sprawić, żeby kilka klas testowych korzystało z jednego kontenera (wzorzec singleton container)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
