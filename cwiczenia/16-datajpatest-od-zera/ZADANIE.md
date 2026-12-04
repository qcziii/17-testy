# 16. @DataJpaTest od zera: zapytania repozytorium

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md) (`@DataJpaTest`)

## Uruchomienie

```bash
./cwiczenia/16-datajpatest-od-zera/check.sh
```

## Zadanie

`ProductRepository` (Spring Data JPA) ma zapytania z nazw metod i z `@Query`. Kod działa. Napisz testy repozytorium w `src/test/java/pl/kurs/testing/ProductRepositoryTest.java` z `@DataJpaTest`: Spring uruchamia tylko warstwę JPA z bazą H2 w pamięci, każdy test jest w transakcji wycofywanej na końcu.

Specyfikacja (opisy są też w Javadocu repozytorium):

| Metoda | Zachowanie |
|---|---|
| `findByCategoryOrderByPriceAsc(category)` | produkty kategorii, **od najtańszego** |
| `findActiveUpTo(max)` | tylko **aktywne** produkty z ceną `<= max` (**włącznie**), od najtańszego |
| `findByNameContainingIgnoreCase(fragment)` | nazwa zawiera fragment, wielkość liter bez znaczenia |
| `findByActiveTrue(pageable)` | strona **aktywnych** produktów |
| `deactivateCreatedBefore(date)` | dezaktywuje produkty utworzone **przed** `date` (sam dzień `date` nie), zwraca liczbę zmienionych |

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **6 mutantów** (zepsutych wersji zapytań). Co najmniej 6 testów, `@DataJpaTest`. Kodu w `src/main` nie zmieniasz.

## Wskazówki

- `@DataJpaTest` jest w Boot 4 w `org.springframework.boot.data.jpa.test.autoconfigure` (zależność `spring-boot-starter-data-jpa-test` jest w `pom.xml`).
- Dane przygotuj w `@BeforeEach` przez `repository.save(...)` albo `TestEntityManager.persist(...)` (`@Autowired TestEntityManager`, w Boot 4 klasa jest w `org.springframework.boot.jpa.test.autoconfigure`). Pomieszaj kolejność i ceny, dodaj produkt nieaktywny, produkt dokładnie w cenie granicznej i produkt utworzony dokładnie w dniu granicznym.
- Ceny to `BigDecimal`: do porównań użyj `extracting(Product::getName)` zamiast porównywania cen przez `equals`.
- `@Modifying` zmienia bazę z pominięciem kontekstu utrwalania: encje już wczytane do pamięci **nie wiedzą** o zmianie. Po `deactivateCreatedBefore` zrób `entityManager.clear()` (albo `@Modifying(clearAutomatically = true)` w kodzie, ale kodu nie zmieniasz) i wczytaj produkty jeszcze raz.
- Strona: `repository.findByActiveTrue(PageRequest.of(0, 2, Sort.by("price")))`, sprawdź `getContent()` i `getTotalElements()`.

## Pytania dodatkowe

1. Co jest w kontekście `@DataJpaTest`, a czego nie ma (kontrolery, serwisy)?
2. Dlaczego zapytania z nazw metod też warto testować, skoro „generuje je Spring”?
3. Co się stanie, gdy po `@Modifying` odczytasz encję, którą wcześniej zapisałeś w tym samym teście, bez `clear()`?
4. H2 to nie PostgreSQL. Jakie zapytania mogą działać na H2, a nie działać na produkcyjnej bazie (i odwrotnie)? Patrz ćwiczenia 21-23.

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
