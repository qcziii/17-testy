package pl.kurs.testing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events/{eventId}")
public class ReservationController {

    public record ReservationRequest(@Min(1) @Max(10) int seats) {
    }

    public record SeatsResponse(long eventId, int available) {
    }

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserve(@PathVariable long eventId, @Valid @RequestBody ReservationRequest request) {
        return reservationService.reserve(eventId, request.seats());
    }

    @GetMapping("/seats")
    public SeatsResponse seats(@PathVariable long eventId) {
        return new SeatsResponse(eventId, reservationService.availableSeats(eventId));
    }

    @ExceptionHandler(SoldOutException.class)
    public ProblemDetail soldOut(SoldOutException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
