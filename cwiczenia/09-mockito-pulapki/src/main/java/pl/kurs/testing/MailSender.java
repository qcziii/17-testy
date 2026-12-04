package pl.kurs.testing;

public interface MailSender {

    void send(String to, String subject, String body);
}
