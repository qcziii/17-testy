package pl.kurs.testing;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    public Product get(long id) {
        return Optional.ofNullable(products.get(id)).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(ProductRequest request) {
        Product product = new Product(ids.incrementAndGet(), request.name(), request.price(), request.availableFrom());
        products.put(product.id(), product);
        return product;
    }
}
