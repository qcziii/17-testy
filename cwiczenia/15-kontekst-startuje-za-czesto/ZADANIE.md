# 15. Kontekst Springa startuje za często

Poziom: **średni** · Rodzaj: **napraw testy (wydajność)** · Teoria: [06. Testy w Spring Boot](../../teoria/06-testy-w-spring-boot.md) (cache kontekstu)

## Uruchomienie

```bash
./cwiczenia/15-kontekst-startuje-za-czesto/check.sh
```

## Zgłoszenie

Testy sklepu są zielone, ale strasznie wolne: 8 testów, a Spring uruchamia aplikację **6 razy**. W prawdziwym projekcie z bazą i setką beanów to kilka minut zmarnowanych przy każdym `mvn test` (i na każdym buildzie CI).

Liczbę startów zobaczysz w logach: każdy start kontekstu to linia `Started <KlasaTestu> in ... seconds` w `target/surefire-reports/*-output.txt`.

## Zadanie

Zmień testy tak, żeby **wszystkie klasy korzystały z jednego kontekstu Springa** (uruchomionego raz), a testy dalej przechodziły i sprawdzały to samo.

## Jak to jest sprawdzane

`check.sh` uruchamia testy, liczy starty kontekstu (ma być **1**), zabrania `@DirtiesContext` i uruchamia 3 mutanty (żeby testów nie dało się „przyspieszyć”, wyrzucając asercje). Kodu w `src/main` nie zmieniasz.

## Wskazówki

- Spring cache'uje kontekst między klasami testowymi, ale tylko wtedy, gdy konfiguracja jest **identyczna**. Do klucza cache należą m.in.: adnotacje konfiguracji (`@SpringBootTest`, `@AutoConfigureMockMvc`), `@TestPropertySource`, `@ActiveProfiles`, **zestaw beanów z `@MockitoBean`**.
- Porównaj nagłówki 5 klas testowych. Co się w nich różni?
- `@DirtiesContext(AFTER_EACH_TEST_METHOD)` wyrzuca kontekst po każdym teście. Po co tu był? Jak inaczej zapewnić pusty magazyn zamówień przed testem?
- Wspólna konfiguracja w jednym miejscu: abstrakcyjna klasa bazowa z adnotacjami i polami `@MockitoBean`, po której dziedziczą klasy testowe (pola z `@MockitoBean` w klasie bazowej działają).
- Nadmiarowe adnotacje (`@TestPropertySource` z tą samą wartością co w `application.yml`, profil, który nic nie zmienia) usuń.
- `EmailClient` i `SmsClient` rzucają wyjątek przy prawdziwym użyciu: każdy test, który składa albo anuluje zamówienie, musi mieć je zastąpione mockami.

## Pytania dodatkowe

1. Jak działa cache kontekstów w Spring TestContext? Co jest kluczem?
2. Dlaczego każda klasa z innym zestawem `@MockitoBean` dostaje nowy kontekst?
3. Kiedy `@DirtiesContext` jest naprawdę potrzebny?
4. Czy `@WebMvcTest` i `@SpringBootTest` mogą współdzielić kontekst? Dlaczego?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
