package org.skypro.skyshop.service;

import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.*;
import org.skypro.skyshop.model.search.Searchable;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
public class StorageService {
    private final Map<UUID, Product> products;
    private final Map<UUID, Article> articles;

    private static final UUID ID_SMARTPHONE = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID ID_LAPTOP = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID ID_HEADPHONES = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID ID_ARTICLE = UUID.fromString("00000000-0000-0000-0000-000000000004");

    public StorageService() {
        this.products = new HashMap<>();
        this.articles = new HashMap<>();
        loadTestData();
    }

    private void loadTestData() {

        products.put(ID_SMARTPHONE, new SimpleProduct(ID_SMARTPHONE, "Смартфон", 25000));
        products.put(ID_LAPTOP, new DiscountedProduct(ID_LAPTOP, "Ноутбук", 50000, 15));
        products.put(ID_HEADPHONES, new FixPriceProduct(ID_HEADPHONES, "Наушники"));

        articles.put(ID_ARTICLE, new Article(ID_ARTICLE, "Обзор смартфонов", "В этом обзоре рассмотрим лучшие смартфоны 2024 года"));
    }

    public Collection<Product> getAllProducts() {
        return Collections.unmodifiableCollection(products.values());
    }

    public Collection<Article> getAllArticles() {
        return Collections.unmodifiableCollection(articles.values());
    }

    public Collection<Searchable> getAllSearchable() {
        List<Searchable> all = new ArrayList<>();
        all.addAll(products.values());
        all.addAll(articles.values());
        return Collections.unmodifiableList(all);
    }
    public Optional<Product> getProductById(UUID id) {
        Product product = products.get(id);
        if (product == null) {
            throw new NoSuchProductException("Товар с ID " + id + " не найден");
        }
        return Optional.of(product);
    }
}