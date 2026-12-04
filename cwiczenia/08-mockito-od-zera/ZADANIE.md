# 08. Mockito od zera: zamówienia

Poziom: **średni** · Rodzaj: **napisz od zera** · Teoria: [04. Mockito](../../teoria/04-mockito.md)

## Uruchomienie

```bash
./cwiczenia/08-mockito-od-zera/check.sh
```

## Zadanie

`OrderService` składa i anuluje zamówienia. Korzysta z trzech zależności, które w produkcji rozmawiają ze światem zewnętrznym: bazą (`OrderRepository`), operatorem płatności (`PaymentGateway`) i wysyłką maili (`NotificationSender`). W repo są tylko interfejsy, bez implementacji: w teście jednostkowym zastąpisz je **mockami Mockito**.

Napisz testy w `src/test/java/pl/kurs/testing/OrderServiceTest.java`.

Specyfikacja:

**`placeOrder(customerId, lines)`**

1. Pusta lista pozycji (albo `null`): `IllegalArgumentException`, **nic nie jest obciążane ani zapisywane**.
2. Kwota do obciążenia = suma `cena × ilość` wszystkich pozycji; `paymentGateway.charge(customerId, kwota)`.
3. Płatność udana: zamówienie ze statusem `PAID` i `paymentId` z płatności jest zapisywane (`repository.save`), klient dostaje `orderConfirmed(customerId, id)` z **id zapisanego zamówienia** (id nadaje `save`), metoda zwraca zapisane zamówienie.
4. Płatność odrzucona: zamówienie ze statusem `REJECTED` jest zapisywane, **klient nie dostaje potwierdzenia**.

**`cancel(orderId)`**

5. Brak zamówienia: `OrderNotFoundException`.
6. Tylko zamówienie `PAID` można anulować; każdy inny status: `IllegalStateException`, nic się nie dzieje (żadnego zwrotu, zapisu, maila).
7. Anulowanie: zwrot pieniędzy (`refund(paymentId)`), zapis zamówienia ze statusem `CANCELLED`, mail `orderCancelled(customerId, id)`.

## Jak to jest sprawdzane

Testy mają przechodzić i wykryć **8 mutantów**. Do tego co najmniej 8 testów, mocki (`@Mock` albo `mock()`), `verify`, sprawdzenie, że czegoś nie wywołano (`never()`, `verifyNoInteractions`), i `ArgumentCaptor`. Kodu w `src/main` nie zmieniasz.

## Wskazówki

- `@ExtendWith(MockitoExtension.class)` + pola `@Mock` + `@InjectMocks OrderService service`.
- `repository.save` w mocku domyślnie zwraca `null`. Żeby udawał bazę nadającą id: `when(repository.save(any())).thenAnswer(inv -> { Order o = inv.getArgument(0); o.setId(42L); return o; });`.
- `when(paymentGateway.charge("anna", 2500)).thenReturn(PaymentResult.ok("pay-1"))`: stub z konkretnymi argumentami sprawdza przy okazji, że kwota jest dobra (przy złej kwocie mock zwróci `null`).
- `ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class); verify(repository).save(captor.capture()); assertThat(captor.getValue().getStatus())...`
- `verify(notificationSender, never()).orderConfirmed(any(), any())`, `verifyNoInteractions(paymentGateway, repository)`.

## Pytania dodatkowe

1. Czym się różni mock, stub i spy? Kiedy który?
2. Dlaczego w teście jednostkowym zastępujemy bazę i operatora płatności mockami? Czego taki test NIE sprawdzi?
3. Do czego służy `ArgumentCaptor`? Kiedy lepiej użyć `argThat(...)`?
4. Co robi `MockitoExtension` w trybie strict stubs, gdy przygotujesz stub, którego test nie użył?

## Kiedy skończysz

`check.sh` ma wypisać `WYNIK: wszystkie sprawdzenia przeszły`. Potem odpowiedz na pytania dodatkowe.
