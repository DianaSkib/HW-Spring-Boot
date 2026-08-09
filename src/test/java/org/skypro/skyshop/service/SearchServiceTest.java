package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SearchServiceTest {

    @InjectMocks
    private SearchService searchService;

    @Mock
    private StorageService storageService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void search_whenStorageIsEmpty_returnsEmptyList() {
        // Arrange
        when(storageService.getAllSearchable()).thenReturn(List.of());

        // Act
        List<SearchResult> result = searchService.search("test");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(storageService, times(1)).getAllSearchable();
    }

    @Test
    void search_whenNoMatchingItems_returnsEmptyList() {
        // Arrange
        Searchable mockItem = mock(Searchable.class);
        when(mockItem.getSearchTerm()).thenReturn("other item");
        when(mockItem.getContentType()).thenReturn("product");
        when(mockItem.getId()).thenReturn(UUID.randomUUID());

        when(storageService.getAllSearchable()).thenReturn(List.of(mockItem));

        // Act
        List<SearchResult> result = searchService.search("test");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(storageService, times(1)).getAllSearchable();
    }

    @Test
    void search_whenMatchingItemExists_returnsListWithResult() {
        // Arrange
        Searchable mockItem = mock(Searchable.class);
        String searchTerm = "Смартфон";
        String contentType = "product";
        UUID id = UUID.randomUUID();

        when(mockItem.getSearchTerm()).thenReturn(searchTerm);
        when(mockItem.getContentType()).thenReturn(contentType);
        when(mockItem.getId()).thenReturn(id);

        when(storageService.getAllSearchable()).thenReturn(List.of(mockItem));

        // Act
        List<SearchResult> result = searchService.search("Смарт");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        SearchResult found = result.get(0);
        assertEquals(id.toString(), found.getId());
        assertEquals(searchTerm, found.getName()); // В текущей реализации getName берется из логики fromSearchable
        assertEquals(contentType, found.getContentType());

        verify(storageService, times(1)).getAllSearchable();
    }

    @Test
    void search_whenPatternIsNull_returnsEmptyList() {
        // Arrange
        // Не важно, что возвращает storageService, так как метод должен сразу вернуть пустой список
        when(storageService.getAllSearchable()).thenReturn(List.of());

        // Act
        List<SearchResult> result = searchService.search(null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        // Проверка, что getAllSearchable НЕ был вызван, так как мы вышли раньше
        verify(storageService, never()).getAllSearchable();
    }

    @Test
    void search_whenPatternIsBlank_returnsEmptyList() {
        // Arrange
        when(storageService.getAllSearchable()).thenReturn(List.of());

        // Act
        List<SearchResult> result = searchService.search("   ");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(storageService, never()).getAllSearchable();
    }
}
