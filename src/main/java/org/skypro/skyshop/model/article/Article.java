package org.skypro.skyshop.model.article;

import org.skypro.skyshop.model.search.Searchable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;

public class Article implements Searchable {
    private final UUID id;
    private final String title;
    private final String text;

    public Article(UUID id, String title, String text) {
        this.id = id;
        this.title = title;
        this.text = text;
    }

    // Геттеры
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getText() { return text; }

    @Override
    @JsonIgnore
    public String getSearchTerm() {
        return this.title + " " + this.text;
    }

    @Override
    @JsonIgnore
    public String getContentType() {
        return "article";
    }
}
