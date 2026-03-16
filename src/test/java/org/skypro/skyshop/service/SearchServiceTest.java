package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class SearchServiceTest {
    @Mock
    private StorageService mockStorageService;

    private SearchService searchService;

    @BeforeEach
    void setUp() {
        searchService = new SearchService(mockStorageService);
    }

    // Сценарий 1: Поиск при отсутствии объектов в StorageService
    @Test
    void search_WhenStorageIsEmpty_ShouldReturnEmptyCollection() {
        // Arrange
        when(mockStorageService.getAllSearchables()).thenReturn(Collections.emptyList());

        // Act
        Collection<SearchResult> results = searchService.search("test");

        // Assert
        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(mockStorageService, times(1)).getAllSearchables();
    }

    // Сценарий 2: Поиск, когда объекты есть, но нет подходящих
    @Test
    void search_WhenNoMatches_ShouldReturnEmptyCollection() {
        // Arrange
        List<Searchable> searchables = createTestSearchables();
        when(mockStorageService.getAllSearchables()).thenReturn(searchables);

        // Act
        Collection<SearchResult> results = searchService.search("NonExistentPattern");

        // Assert
        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(mockStorageService, times(1)).getAllSearchables();
    }

    // Сценарий 3: Поиск, когда есть подходящий объект
    @Test
    void search_WhenMatchesExist_ShouldReturnMatchingResults() {
        // Arrange
        List<Searchable> searchables = createTestSearchables();
        when(mockStorageService.getAllSearchables()).thenReturn(searchables);

        // Act
        Collection<SearchResult> results = searchService.search("Простой");

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());

        SearchResult result = results.iterator().next();
        assertEquals("Простой товар", result.getName());
        assertEquals("PRODUCT", result.getContentType());

        verify(mockStorageService, times(1)).getAllSearchables();
    }

    // Сценарий 4: Поиск с пустым паттерном (должен вернуть все объекты)
    @Test
    void search_WithEmptyPattern_ShouldReturnAllSearchables() {
        // Arrange
        List<Searchable> searchables = createTestSearchables();
        when(mockStorageService.getAllSearchables()).thenReturn(searchables);

        // Act
        Collection<SearchResult> results = searchService.search("");

        // Assert
        assertNotNull(results);
        assertEquals(searchables.size(), results.size());
        verify(mockStorageService, times(1)).getAllSearchables();
    }

    // Сценарий 5: Поиск с null паттерном
    @Test
    void search_WithNullPattern_ShouldReturnAllSearchables() {
        // Arrange
        List<Searchable> searchables = createTestSearchables();
        when(mockStorageService.getAllSearchables()).thenReturn(searchables);

        // Act
        Collection<SearchResult> results = searchService.search(null);

        // Assert
        assertNotNull(results);
        assertEquals(searchables.size(), results.size());
        verify(mockStorageService, times(1)).getAllSearchables();
    }

    // Сценарий 6: Поиск регистронезависимый
    @Test
    void search_ShouldBeCaseInsensitive() {
        // Arrange
        List<Searchable> searchables = createTestSearchables();
        when(mockStorageService.getAllSearchables()).thenReturn(searchables);

        // Act
        Collection<SearchResult> results = searchService.search("ПРОСТОЙ");

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Простой товар", results.iterator().next().getName());
    }

    // Вспомогательный метод для создания тестовых объектов
    private List<Searchable> createTestSearchables() {
        List<Searchable> searchables = new ArrayList<>();

        UUID id1 = UUID.randomUUID();
        Product product = new SimpleProduct(id1, "Простой товар", 100);
        searchables.add(product);

        UUID id2 = UUID.randomUUID();
        Article article = new Article(id2, "Статья о тестировании",
                "Здесь рассказывается о тестировании кода");
        searchables.add(article);

        return searchables;
    }
}
