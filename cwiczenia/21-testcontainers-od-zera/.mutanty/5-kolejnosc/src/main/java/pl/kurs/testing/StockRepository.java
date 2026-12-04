package pl.kurs.testing;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Warehouse stock. Uses PostgreSQL-specific SQL (ON CONFLICT, ILIKE): H2 is not enough to test it. */
@Repository
public class StockRepository {

    private final JdbcClient jdbc;

    public StockRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Adds quantity to the product; a new SKU is created. */
    public void add(String sku, int quantity) {
        jdbc.sql("""
                        insert into stock (sku, quantity) values (:sku, :quantity)
                        on conflict (sku) do update set quantity = stock.quantity + excluded.quantity, updated_at = now()
                        """)
                .param("sku", sku)
                .param("quantity", quantity)
                .update();
    }

    /** Takes quantity from stock. False (and nothing changes) when there is not enough or the SKU is unknown. */
    public boolean remove(String sku, int quantity) {
        int updated = jdbc.sql("update stock set quantity = quantity - :quantity, updated_at = now() where sku = :sku and quantity >= :quantity")
                .param("sku", sku)
                .param("quantity", quantity)
                .update();
        return updated == 1;
    }

    public Optional<Integer> quantity(String sku) {
        return jdbc.sql("select quantity from stock where sku = :sku")
                .param("sku", sku)
                .query(Integer.class)
                .optional();
    }

    /** Products with quantity <= threshold (inclusive), smallest quantity first, then by SKU. */
    public List<StockItem> lowStock(int threshold) {
        return jdbc.sql("select sku, quantity from stock where quantity <= :threshold order by quantity desc, sku")
                .param("threshold", threshold)
                .query(StockItem.class)
                .list();
    }

    /** SKUs containing the fragment, letter case ignored, alphabetically. */
    public List<String> search(String fragment) {
        return jdbc.sql("select sku from stock where sku ilike :pattern order by sku")
                .param("pattern", "%" + fragment + "%")
                .query(String.class)
                .list();
    }

    public void deleteAll() {
        jdbc.sql("delete from stock").update();
    }
}
