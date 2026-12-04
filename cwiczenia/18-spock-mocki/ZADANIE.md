# 18. Spock: mocki i interakcje

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [08. Groovy i Spock](../../teoria/08-groovy-i-spock.md) (mocki)

## Uruchomienie

```bash
./cwiczenia/18-spock-mocki/check.sh
```

## Zadanie

`RegistrationService` rejestruje użytkowników. Zależności (`UserRepository`, `PasswordHasher`, `MailSender`) to interfejsy bez implementacji. Napisz specyfikację `src/test/groovy/pl/kurs/testing/RegistrationServiceSpec.groovy` z **mockami Spocka** (bez Mockito).

Specyfikacja `register(email, name, password)`:

1. E-mail jest normalizowany: bez spacji na początku i końcu, małymi literami (`" Anna@Example.COM "` → `"anna@example.com"`). Wszędzie dalej używany jest znormalizowany adres.
2. Hasło krótsze niż **8** znaków: `IllegalArgumentException`, nic nie jest zapisywane ani wysyłane.
3. E-mail zajęty (`existsByEmail` zwraca `true`): `EmailTakenException`, **nic nie jest zapisywane, mail nie jest wysyłany**.
4. Zapisywany jest użytkownik z hashem hasła (`hasher.hash(password)`), **nigdy z hasłem jawnym**.
5. Po zapisie: mail powitalny `sendWelcome(email, name)`. Metoda zwraca użytkownika zwróconego przez `save`.

## Jak to jest sprawdzane

Specyfikacja ma przechodzić i wykryć **7 mutantów**. Wymagane: `Mock()`/`Stub()`, interakcje `1 *` i `0 *`, stubowanie `>>`, bez Mockito i JUnit. Kodu w `src/main` nie zmieniasz.

## Wskazówki

```groovy
def users = Mock(UserRepository)
def hasher = Stub(PasswordHasher) { hash(_) >> 'HASH' }
def mailSender = Mock(MailSender)
def service = new RegistrationService(users, hasher, mailSender)

def "rejestracja zapisuje hash hasła"() {
    when:
    service.register('anna@example.com', 'Anna', 'tajne123')

    then:
    1 * users.existsByEmail('anna@example.com') >> false
    1 * users.save({ it.passwordHash() == 'HASH' }) >> new User(1, 'anna@example.com', 'Anna', 'HASH')
    1 * mailSender.sendWelcome('anna@example.com', 'Anna')
}
```

- `1 * mock.metoda(argumenty)`: dokładnie jedno wywołanie; `0 * mock.metoda(_)`: żadnego; `_` to dowolny argument, `_ *` dowolna liczba razy.
- Ograniczenie argumentu domknięciem: `users.save({ it.email() == 'anna@example.com' })`.
- **Pułapka:** jeśli to samo wywołanie stubujesz (`>>`) i sprawdzasz (`1 *`), zrób to **w jednej linii w `then:`**. Osobny stub w `given:` i osobne `1 *` w `then:` sprawią, że stub zostanie zignorowany (więcej w ćwiczeniu 19).
- Kolejność wywołań: dwa bloki `then:` jeden po drugim sprawdzają, że interakcje z pierwszego zaszły przed interakcjami z drugiego.

## Pytania dodatkowe

1. Czym się różni `Mock()`, `Stub()` i `Spy()` w Spocku?
2. Gdzie w Spocku deklaruje się interakcje i dlaczego w bloku `then:`, skoro wywołanie dzieje się w `when:`?
3. Porównaj `1 * users.save(_)` w Spocku z `verify(users).save(any())` w Mockito.
4. Co sprawdza mutant „mail wysyłany przed sprawdzeniem e-maila”? Jak napisać test, który go wykryje?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
