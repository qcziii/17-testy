package pl.kurs.testing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LibraryController {

    public record LoanRequest(@NotNull Long bookId, @NotBlank String reader) {
    }

    public record LoanResponse(Long id, Long bookId, String title, String reader, boolean active) {
        static LoanResponse of(Loan loan) {
            return new LoanResponse(loan.getId(), loan.getBook().getId(), loan.getBook().getTitle(), loan.getReader(), loan.isActive());
        }
    }

    public record BookResponse(Long id, String title, boolean available) {
    }

    private final LoanService loanService;

    public LibraryController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/api/loans")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse borrow(@Valid @RequestBody LoanRequest request) {
        return LoanResponse.of(loanService.borrow(request.bookId(), request.reader()));
    }

    @PostMapping("/api/loans/{id}/return")
    public LoanResponse giveBack(@PathVariable long id) {
        return LoanResponse.of(loanService.giveBack(id));
    }

    @GetMapping("/api/readers/{reader}/loans")
    public List<LoanResponse> activeLoans(@PathVariable String reader) {
        return loanService.activeLoans(reader).stream().map(LoanResponse::of).toList();
    }

    @GetMapping("/api/books/{id}")
    public BookResponse book(@PathVariable long id) {
        Book book = loanService.book(id);
        return new BookResponse(book.getId(), book.getTitle(), book.isAvailable());
    }
}
