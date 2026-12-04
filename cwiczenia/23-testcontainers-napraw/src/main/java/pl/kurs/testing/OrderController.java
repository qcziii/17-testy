package pl.kurs.testing;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orders;

    public OrderController(OrderRepository orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder create(@Valid @RequestBody OrderRequest request) {
        return orders.save(new PurchaseOrder(request.customer().trim(), request.total()));
    }

    @GetMapping
    public List<PurchaseOrder> byCustomer(@RequestParam String customer) {
        return orders.findByCustomerIgnoreCaseOrderByIdDesc(customer);
    }

    @GetMapping("/top")
    public List<OrderRepository.CustomerSpend> top(@RequestParam(defaultValue = "3") int n) {
        return orders.topCustomers(n);
    }
}
