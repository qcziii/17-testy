package pl.kurs.testing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.Clock;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RemindOneTest {

    @Mock
    CustomerRepository customers;
    @Mock
    MailSender mailSender;

    ReminderTemplates templates;
    ReminderService service;

    @BeforeEach
    void setUp() {
        templates = spy(new ReminderTemplates());
        service = new ReminderService(customers, mailSender, templates, Clock.systemUTC());
    }

    @Test
    @DisplayName("przypomnienie na żądanie, także dla VIP; treść z szablonu")
    void remindVip() {
        when(customers.findById(3)).thenReturn(Optional.of(ReminderServiceTest.VIP));
        when(templates.body(any(), anyLong())).thenReturn("TREŚĆ");

        service.remindOne(3);

        verify(mailSender).send("prezes@example.com", "Przypomnienie o płatności", "TREŚĆ");
    }

    @Test
    @DisplayName("klient bez zaległości: wyjątek, bez maila")
    void nothingUnpaid() {
        when(customers.findById(4)).thenReturn(Optional.of(new Customer(4, "Celina", "celina@example.com", 0, false)));

        assertThatThrownBy(() -> service.remindOne(4)).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(mailSender);
    }

    @Test
    @DisplayName("nieznany klient: NoSuchElementException")
    void unknownCustomer() {
        when(customers.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.remindOne(99)).isInstanceOf(NoSuchElementException.class);
    }
}
