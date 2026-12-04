# 13. @SpringBootTest od zera: wypożyczalnia

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md), [07. MockMvc](../../teoria/07-mockmvc.md)

## Uruchomienie

```bash
./cwiczenia/13-springboottest-od-zera/check.sh
```

## Zadanie

Aplikacja biblioteki (Spring Boot 4, JPA, H2 w pamięci). Przy starcie `data.sql` wstawia 5 książek o id 1-5 (`Solaris`, `Hobbit`, `Lalka`, `Pan Tadeusz`, `Quo Vadis`). Kod działa.

Napisz **test integracyjny** `src/test/java/pl/kurs/testing/LibraryIntegrationTest.java`: cała aplikacja (`@SpringBootTest`) z prawdziwą bazą H2, żądania przez `MockMvc`, **bez mocków**. Test ma sprawdzać, że warstwy (kontroler, serwis, JPA, baza) działają razem.

API:

| Żądanie | Odpowiedź |
|---|---|
| `POST /api/loans` `{"bookId":1,"reader":"anna"}` | 201, `{"id":..,"bookId":1,"title":"Solaris","reader":"anna","active":true}`; książka staje się niedostępna |
| `POST /api/loans` na wypożyczoną książkę | **409** |
| `POST /api/loans` na nieistniejącą książkę | 404 |
| `POST /api/loans`, gdy czytelnik ma już **3** aktywne wypożyczenia | **422** |
| `POST /api/loans/{id}/return` | 200, `active: false`; książka znowu dostępna |
| drugi zwrot tego samego wypożyczenia | **409** |
| `GET /api/books/{id}` | `{"id":1,"title":"Solaris","available":true}` |
| `GET /api/readers/{reader}/loans` | tylko **aktywne** wypożyczenia czytelnika |

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **6 mutantów**. Co najmniej 7 testów, `@SpringBootTest`, żadnych mocków (`@MockitoBean`, Mockito). Kodu w `src/main` nie zmieniasz.

## Wymagania

- Testy mają być niezależne: każdy przechodzi sam i w dowolnej kolejności. Baza H2 jest wspólna dla wszystkich testów w kontekście Springa, więc pomyśl, jak sprzątać po teście (podpowiedź: `@Transactional` na klasie testowej).

## Wskazówki

- `@SpringBootTest` + `@AutoConfigureMockMvc` (w Boot 4: `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`) + `@Autowired MockMvc`.
- `@Transactional` na klasie testowej: każdy test w transakcji, która na końcu jest **wycofywana**, więc dane z jednego testu nie trafiają do następnego. Działa z MockMvc, bo żądanie wykonuje się w tym samym wątku.
- Id wypożyczenia odczytasz z odpowiedzi: `String json = mockMvc.perform(...).andReturn().getResponse().getContentAsString();` i np. `JsonPath.read(json, "$.id")` (`com.jayway.jsonpath.JsonPath`).
- Test limitu: wypożycz 3 różne książki, czwarta ma dać 422.
- Możesz też wstrzyknąć repozytorium (`@Autowired BookRepository`) i sprawdzić stan bazy bezpośrednio.

## Pytania dodatkowe

1. Czym test integracyjny różni się od jednostkowego? Co wykrywa jeden, czego nie wykryje drugi?
2. Dlaczego `@Transactional` na teście wycofuje zmiany? Kiedy to NIE zadziała (podpowiedź: ćwiczenie 14)?
3. Ile razy Spring tworzy kontekst, jeśli masz 5 klas z identyczną konfiguracją `@SpringBootTest`?
4. Jakie są wady testów integracyjnych (czas, diagnoza błędu)? Jak dobierać proporcje testów (piramida testów)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
