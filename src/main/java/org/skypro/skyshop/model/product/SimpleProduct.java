package org.skypro.skyshop.model.product;

import java.util.UUID;

public class SimpleProduct extends Product {
    public SimpleProduct(UUID id, String name, int price) {
        super(id, name, price);
        if (price <= 0) {
            throw new IllegalArgumentException("Цена должна быть строго больше 0");
        }
    }

    @Override
    public boolean isSpecial() {
        return false;
    }
}
