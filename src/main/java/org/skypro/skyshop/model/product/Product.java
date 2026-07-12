package org.skypro.skyshop.model.product;

import org.skypro.skyshop.model.search.Searchable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;

public abstract class Product implements Searchable {
    private final UUID id;
    private final String name;
    private final int price;

    // Конструктор
    public Product(UUID id, String name, int price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Геттеры (вместо @Getter)
    public UUID getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }

    @Override
    @JsonIgnore
    public String getSearchTerm() {
        return this.name;
    }

    @Override
    @JsonIgnore
    public String getContentType() {
        return "product";
    }

    public boolean isSpecial() {
        return false;
    }
}
