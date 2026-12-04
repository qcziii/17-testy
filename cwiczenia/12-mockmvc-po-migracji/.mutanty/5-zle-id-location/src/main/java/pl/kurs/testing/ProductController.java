package pl.kurs.testing;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final CurrencyConverter currencyConverter;

    public ProductController(ProductService productService, CurrencyConverter currencyConverter) {
        this.productService = productService;
        this.currencyConverter = currencyConverter;
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable long id) {
        return productService.get(id);
    }

    /** Price in PLN, or converted when ?currency= is given. */
    @GetMapping("/{id}/price")
    public PriceResponse price(@PathVariable long id, @RequestParam(defaultValue = "PLN") String currency) {
        Product product = productService.get(id);
        if (currency.equals("PLN")) {
            return new PriceResponse(product.price(), "PLN");
        }
        return new PriceResponse(currencyConverter.fromPln(product.price(), currency), currency);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        Product product = productService.create(request);
        return ResponseEntity.created(URI.create("/api/products/" + request.name())).body(product);
    }
}
