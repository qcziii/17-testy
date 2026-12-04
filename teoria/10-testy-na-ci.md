# 10. Testy na CI: „u mnie działa”

Ćwiczenia: [06](../cwiczenia/06-kolejnosc-i-wspolny-stan/ZADANIE.md), [07](../cwiczenia/07-u-mnie-dziala-na-ci-nie/ZADANIE.md), [22](../cwiczenia/22-h2-to-nie-postgres/ZADANIE.md), [23](../cwiczenia/23-testcontainers-napraw/ZADANIE.md).

CI (Continuous Integration: GitHub Actions, GitLab CI, Jenkins) uruchamia `mvn verify` przy każdym pushu, na **czystej maszynie**. Testy, które przechodzą tylko u Ciebie, zależą od czegoś, czego na CI nie ma albo co jest inne.

## Typowe przyczyny

| Zależność od… | Na Twoim komputerze | Na CI | Poprawka |
|---|---|---|---|
| strefy czasowej | `Europe/Warsaw` | `UTC` | `Clock` wstrzykiwany do kodu, w teście `Clock.fixed(..., ZoneId.of(...))` |
| bieżącej daty | „dziś” jest wtorek | test uruchomiony w sobotę albo 31 grudnia | `Clock.fixed` |
| języka/regionu (`Locale`) | `pl_PL`: `1 234,50 zł` | `en_US`: `1,234.50` | jawny `Locale` w kodzie (`NumberFormat.getInstance(Locale.of("pl", "PL"))`) |
| systemu plików | Windows: `C:\raporty`, `\` | Linux: `/`, wielkość liter w nazwach ma znaczenie | `Path.of(...)`, `@TempDir`, zasoby z classpath |
| końców linii | `\r\n` | `\n` | `lines()`, `System.lineSeparator()`, `.gitattributes` |
| kolejności testów | zawsze ta sama | inna (inna kolejność plików, równoległość) | testy niezależne ([05](05-zle-testy.md)) |
| usług na komputerze | lokalny PostgreSQL na 5432 | nic tam nie ma | Testcontainers ([09](09-testcontainers.md)) |
| szybkości | szybki laptop | wolna, współdzielona maszyna | żadnego `sleep` ani ciasnych limitów czasu |
| danych w bazie / plików z poprzedniego uruchomienia | zostały | czysta maszyna | każdy test przygotowuje swoje dane |

## Czas: wstrzykuj Clock

```java
@Service
public class LoanPolicy {
    private final Clock clock;

    public LoanPolicy(Clock clock) { this.clock = clock; }

    public LocalDate dueDate() {
        return LocalDate.now(clock).plusDays(30);       // nie LocalDate.now()
    }
}

@Bean
Clock clock() {                                         // produkcja
    return Clock.system(ZoneId.of("Europe/Warsaw"));
}

// test
Clock clock = Clock.fixed(Instant.parse("2026-03-10T23:30:00Z"), ZoneId.of("Europe/Warsaw"));
// w Warszawie jest już 11 marca, 00:30: dobra wartość do sprawdzenia granicy dnia
```

`Clock.systemDefaultZone()`, `Clock.systemUTC()`, `LocalDate.now()` w kodzie albo w teście to ukryta zależność od maszyny.

## Jak odtworzyć środowisko CI u siebie

```bash
# inna strefa i język dla JVM z testami
mvn test -DargLine="-Duser.timezone=Pacific/Kiritimati -Duser.language=en -Duser.country=US"

# inna kolejność klas i metod
mvn test -Dsurefire.runOrder=reversealphabetical \
         -Djunit.jupiter.testmethod.order.default='org.junit.jupiter.api.MethodOrderer$Random'

# czysto, jak na CI
mvn clean verify
```

`Pacific/Kiritimati` (UTC+14) i `Etc/GMT+12` (UTC−12) to dobre strefy do testów: różnica jest tak duża, że w nich prawie zawsze jest „inny dzień” niż w UTC.

## Niestabilne (flaky) testy

Test, który raz przechodzi, a raz nie, bez zmian w kodzie. Przyczyny: wspólny stan, kolejność, czas, wyścigi wątków, `HashSet`, zewnętrzne usługi, limity czasu. Ponowne uruchamianie „aż przejdzie” (`rerunFailingTestsCount`) ukrywa problem. Znajdź przyczynę: uruchom test w pętli, z losową kolejnością, z inną strefą.

## Raporty z testów

- `target/surefire-reports/*.txt`: krótki wynik każdej klasy,
- `target/surefire-reports/TEST-*.xml`: wynik każdego testu (CI pokazuje je w interfejsie),
- `target/surefire-reports/*-output.txt`: wszystko, co test i aplikacja wypisały (logi Springa, SQL); w tym repo włączone `redirectTestOutputToFile`.

Na CI zapisuj te pliki jako artefakty: bez nich zostaje tylko „Tests failed”.

## Pytania sprawdzające

1. Wymień pięć rzeczy, którymi środowisko CI może się różnić od Twojego komputera.
2. Dlaczego `LocalDate.now()` w kodzie utrudnia testy? Jak to poprawić?
3. Jak uruchomić testy lokalnie tak, jakby JVM działała w innej strefie czasowej i języku?
4. Dlaczego automatyczne ponawianie niestabilnych testów jest złym rozwiązaniem?
5. Gdzie znajdziesz logi aplikacji z konkretnej klasy testowej?
