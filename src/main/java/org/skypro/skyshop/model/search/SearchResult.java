package org.skypro.skyshop.model.search;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public class SearchResult {
    private final String id;
    private final String name;
    private final String contentType;

    @JsonCreator
    public SearchResult(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("contentType") String contentType) {
        this.id = id;
        this.name = name;
        this.contentType = contentType;
    }

    public static SearchResult fromSearchable(Searchable item) {
        return new SearchResult(
                item.getId().toString(),
                item instanceof org.skypro.skyshop.model.article.Article
                        ? ((org.skypro.skyshop.model.article.Article) item).getTitle()
                        : ((org.skypro.skyshop.model.product.Product) item).getName(),
                item.getContentType()
        );
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContentType() {
        return contentType;
    }
}
