package pl.kurs.testing;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    public record OrderRequest(String email, String phone, long net) {
    }

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order place(@RequestBody OrderRequest request) {
        return orderService.place(request.email(), request.phone(), request.net());
    }

    @PostMapping("/{id}/cancel")
    public Order cancel(@PathVariable long id) {
        return orderService.cancel(id);
    }

    @GetMapping
    public List<Order> all() {
        return orderService.all();
    }
}
