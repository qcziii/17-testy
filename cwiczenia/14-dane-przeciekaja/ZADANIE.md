# 14. Dane przeciekają między testami

Poziom: **średni/trudny** · Rodzaj: **napraw testy** · Teoria: [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md) (transakcje w testach, sprzątanie danych)

## Uruchomienie

```bash
./cwiczenia/14-dane-przeciekaja/check.sh
```

## Zgłoszenie

Aplikacja zadań (TODO) ma trzy klasy testów integracyjnych. Każda uruchomiona osobno jest zielona. Uruchomione razem: raz czerwona jest jedna, raz druga, zależnie od kolejności. Kod (`TaskController`) jest poprawny.

API: `POST /api/tasks` (201), `GET /api/tasks` (lista), `POST /api/tasks/{id}/done`, `GET /api/tasks/stats` (`{"open": n, "done": m}`).

## Zadanie

Popraw testy tak, żeby każdy test zaczynał od pustej bazy i niczego po sobie nie zostawiał, niezależnie od kolejności klas i metod.

## Jak to jest sprawdzane

`check.sh` uruchamia testy 3 razy w różnych kolejnościach klas i metod. Do tego zakaz `@DirtiesContext` i wymuszania kolejności oraz **4 mutanty**. Uwaga: jeden z mutantów (brak `@Transactional` w `markDone`) wykryje tylko test, który **nie** działa we wspólnej transakcji z kodem. Kodu w `src/main` nie zmieniasz.

## Wskazówki

- Wszystkie trzy klasy korzystają z **tej samej** bazy H2 w pamięci (`jdbc:h2:mem:tasks` w `application.yml`), nawet jeśli Spring utworzy dla nich różne konteksty.
- `@Transactional` na klasie testowej: test działa w transakcji wycofywanej na końcu. Ale to działa tylko wtedy, gdy kod aplikacji wykonuje się **w wątku testu** (MockMvc tak, prawdziwy serwer HTTP z `RANDOM_PORT` nie: żądanie obsługuje wątek Tomcata, w osobnej, zatwierdzanej transakcji).
- Druga strona medalu: w teście `@Transactional` encje zmienione przez kod siedzą w tym samym kontekście utrwalania co test. Test „widzi” zmianę, której kod nigdy by nie zapisał do bazy.
- Sprzątanie bez transakcji: `@BeforeEach` / `@AfterEach` z `repository.deleteAll()`, albo `@Sql(scripts = ..., executionPhase = AFTER_TEST_METHOD)`.
- `@DirtiesContext` też „pomoże” (nowy kontekst Springa), ale kosztuje kilka sekund na każdy restart, a przy wspólnej bazie i tak nie wystarczy.

## Pytania dodatkowe

1. Dlaczego `@Transactional` na teście z `webEnvironment = RANDOM_PORT` niczego nie wycofuje?
2. Jak `@Transactional` na teście może ukryć błąd w kodzie (brakującą transakcję albo brakujący `flush`)?
3. Porównaj sposoby sprzątania: rollback, `deleteAll`, `@Sql`, nowa baza (Testcontainers), `@DirtiesContext`. Zalety i wady.
4. Kiedy test zależny od danych z `data.sql` jest w porządku, a kiedy to proszenie się o kłopoty?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
