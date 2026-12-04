# 12. MockMvc po migracji na Spring Boot 4

Poziom: **średni (6 błędów w teście)** · Rodzaj: **napraw testy** · Teoria: [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md) (zmiany w Boot 4), [07. MockMvc](../../teoria/07-mockmvc.md)

## Uruchomienie

```bash
./cwiczenia/12-mockmvc-po-migracji/check.sh
```

## Zgłoszenie

Projekt sklepu przeszedł ze Spring Boot 3.3 na Spring Boot 4. Kod aplikacji zmigrowano i działa (sprawdzone ręcznie i na produkcji). Testu kontrolera `ProductControllerTest` nikt nie ruszał: najpierw się nie kompiluje, a po naprawieniu kompilacji jest czerwony.

Kontrakt API (tak działa kod):

| Żądanie | Odpowiedź |
|---|---|
| `GET /api/products/{id}` | 200, JSON `{"id":1,"name":"Kubek","price":42.50,"availableFrom":"2026-01-15"}` |
| brak produktu | 404 |
| `GET /api/products/{id}/price` | 200, `{"amount":42.50,"currency":"PLN"}` |
| `GET /api/products/{id}/price?currency=EUR` | 200, kwota przeliczona przez `CurrencyConverter` |
| `POST /api/products` (JSON) | 201, `Location: /api/products/{id}`, w treści produkt |

## Zadanie

Napraw test tak, żeby działał ze Spring Boot 4 i sprawdzał kontrakt API. Jedna metoda testowa może mieć więcej niż jeden problem.

## Wymagania

- Nie zmieniaj kodu w `src/main` i nie usuwaj testów; `check.sh` uruchamia je na 5 mutantach.

## Wskazówki

- Spring Boot 4 podzielił moduł testowy: `@WebMvcTest` jest teraz w `org.springframework.boot.webmvc.test.autoconfigure` (artefakt `spring-boot-webmvc-test`). IntelliJ podpowie import, jeśli zależność jest w `pom.xml`.
- `@MockBean` (przestarzały od Boot 3.4) w Boot 4 **usunięto**. Następca: `@MockitoBean` ze Spring Framework (`org.springframework.test.context.bean.override.mockito`).
- „Failed to load ApplicationContext”: przeczytaj ostatnie `Caused by`. Jakich beanów potrzebuje kontroler (konstruktor)? Które z nich `@WebMvcTest` tworzy, a których nie?
- Porównywanie JSON jako tekstu (`content().string(...)`) psuje się przy zmianie kolejności pól albo formatu liczby. Do porównania struktury jest `content().json(...)`, do pojedynczych pól `jsonPath`.
- Status 415 (Unsupported Media Type): skąd serwer ma wiedzieć, że treść żądania to JSON?
- `jsonPath("$.id").value("1")`: tekst `"1"` to nie liczba `1`.

## Pytania dodatkowe

1. Jakie zmiany w testach przynosi Spring Boot 4 (moduły testowe, `@MockitoBean`, Jackson 3)?
2. Czym się różni `@MockitoBean` od `@Mock`? Gdzie trafia mock z `@MockitoBean`?
3. Dlaczego `@WebMvcTest` nie tworzy beanów `@Service` i `@Component`? Jak dołączyć prawdziwy bean (`@Import`)?
4. Kiedy porównać cały JSON (`content().json`), a kiedy pojedyncze pola (`jsonPath`)? Co robi tryb `strict` w `json()`?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
