package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-02T08:00:00Z"), ZoneId.of("Europe/Warsaw"));

    static final Customer ANNA = new Customer(1, "Anna", "anna@example.com", 12550, false);
    static final Customer BARTEK = new Customer(2, "Bartek", "bartek@example.com", 4000, false);
    static final Customer VIP = new Customer(3, "Prezes", "prezes@example.com", 99900, true);

    @Mock
    CustomerRepository customers;
    @Mock
    MailSender mailSender;
    @Mock
    ReminderTemplates templates;
    @Mock
    Clock clock;

    @InjectMocks
    ReminderService service;

    @Test
    @DisplayName("przypomnienie dostaje każdy dłużnik oprócz VIP")
    void remindersForNonVipOnly() {
        when(customers.findWithUnpaidInvoices(LocalDate.of(2026, 3, 1))).thenReturn(List.of(ANNA, BARTEK, VIP));

        int sent = service.sendReminders();

        assertThat(sent).isEqualTo(2);
        verify(mailSender, never()).send(eq("prezes@example.com"), anyString(), anyString());
    }

    @Test
    @DisplayName("mail trafia na adres klienta z tematem z szablonu")
    void mailToCustomerAddress() {
        when(customers.findWithUnpaidInvoices(LocalDate.of(2026, 3, 2))).thenReturn(List.of(ANNA, BARTEK));
        when(templates.subject(ANNA)).thenReturn("Przypomnienie o płatności");

        service.sendReminders();

        verify(mailSender).send(eq("anna@example.com"), "Przypomnienie o płatności", anyString());
    }

    @Test
    @DisplayName("wysyła po jednym mailu do każdego dłużnika")
    void oneMailPerCustomer() {
        when(customers.findWithUnpaidInvoices(LocalDate.of(2026, 3, 2))).thenReturn(List.of(ANNA, BARTEK));

        service.sendReminders();

        verify(mailSender).send(anyString(), anyString(), anyString());
    }
}
