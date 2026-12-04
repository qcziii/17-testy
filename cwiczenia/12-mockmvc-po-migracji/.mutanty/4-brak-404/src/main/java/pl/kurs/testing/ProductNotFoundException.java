package pl.kurs.testing;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(long id) {
        super("Nie ma produktu " + id);
    }
}
