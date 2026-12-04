package pl.kurs.testing;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Product {

    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private String category;
    private BigDecimal price;
    private boolean active = true;
    private LocalDate createdAt;

    protected Product() {
    }

    public Product(String name, String category, BigDecimal price, LocalDate createdAt) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDate getCreatedAt() { return createdAt; }
}
