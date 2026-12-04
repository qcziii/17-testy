# 07. U mnie działa, na CI nie

Poziom: **średni (4 problemy)** · Rodzaj: **napraw testy** · Teoria: [05. Złe testy](../../teoria/05-zle-testy.md) (czas, strefa, Locale, pliki), [10. Testy na CI](../../teoria/10-testy-na-ci.md)

## Uruchomienie

```bash
./cwiczenia/07-u-mnie-dziala-na-ci-nie/check.sh
```

## Zgłoszenie

„Testy wypożyczeń pisałem 4 marca 2025 i wszystko było zielone. Teraz u mnie część jest czerwona, a na serwerze CI (strefa UTC, angielski system, Linux) czerwone jest prawie wszystko. Kodu nikt nie ruszał”.

Kod jest poprawny i specjalnie zaprojektowany pod testy:

- `LoanPolicy` bierze „dziś” z wstrzykniętego `java.time.Clock` (termin = dziś + 14 dni, kara 50 gr za każdy dzień po terminie, zwrot w dniu terminu bez kary),
- `MoneyFormatter.format(grosze, locale)` formatuje kwotę według **podanego** `Locale`,
- `ReportWriter.write(dir, fileName, lines)` zapisuje plik z liniami i zwraca jego ścieżkę.

## Zadanie

Popraw testy tak, żeby dawały **ten sam wynik zawsze**: każdego dnia, w każdej strefie czasowej, w każdym języku systemu i na każdym systemie operacyjnym.

## Jak to jest sprawdzane

`check.sh` uruchamia testy 3 razy: z Twoimi ustawieniami, jak na serwerze w strefie UTC+14 z angielskim systemem i jak na serwerze w strefie UTC-12 z japońskim. Wszystkie razy testy mają przechodzić. Dodatkowo: brak ścieżek z `\\`, brak zegara systemowego i `Locale.getDefault()` w testach, kod bez zmian i 5 mutantów.

## Wymagania

- Nie zmieniaj kodu w `src/main`.
- Daty w asercjach mają być stałe (`LocalDate.of(...)`), nie liczone z „dziś”.

## Wskazówki

- `Clock.fixed(Instant.parse("2025-03-04T09:00:00Z"), ZoneId.of("Europe/Warsaw"))`: zegar, który zawsze pokazuje tę samą chwilę. Kod już przyjmuje `Clock`, wystarczy go podać.
- `LocalDate.now()` i `LocalDate.now(Clock.systemUTC())`: o której godzinie (w Polsce) dają różne daty?
- `Locale.getDefault()` to język systemu, na którym test akurat się uruchamia. Jaki jest na serwerze CI?
- Ścieżka `"target\\raporty\\plik.txt"` działa tylko na Windows. `Path.resolve(...)` działa wszędzie. Do plików w testach jest `@TempDir`.
- `Files.write(path, lines)` kończy linie separatorem systemu: `\n` na Linuksie, `\r\n` na Windows. Porównuj linie (`Files.readAllLines`), nie cały tekst.

## Pytania dodatkowe

1. Dlaczego kod biznesowy nie powinien wołać `LocalDate.now()` bez argumentu? Jak wstrzyknąć `Clock` jako bean w Springu?
2. Co to są `Instant`, `LocalDate`, `LocalDateTime`, `ZonedDateTime`? Która z nich zależy od strefy?
3. Jak uruchomić testy w innej strefie albo z innym `Locale` z linii poleceń (`-Duser.timezone`, `-Duser.language`)?
4. Dlaczego nie należy pisać plików testowych do stałych katalogów (np. `target/raporty` albo `C:\temp`)?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
