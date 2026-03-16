package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class BasketServiceTest {
    @Mock
    private ProductBasket mockProductBasket;

    @Mock
    private StorageService mockStorageService;

    private BasketService basketService;

    @BeforeEach
    void setUp() {
        basketService = new BasketService(mockProductBasket, mockStorageService);
    }

    // Сценарий 1: Добавление несуществующего товара выбрасывает исключение
    @Test
    void addProduct_WhenProductDoesNotExist_ShouldThrowNoSuchProductException() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(mockStorageService.getProductById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchProductException.class, () -> {
            basketService.addProduct(nonExistentId);
        });

        verify(mockStorageService, times(1)).getProductById(nonExistentId);
        verify(mockProductBasket, never()).addProduct(any());
    }

    // Сценарий 2: Добавление существующего товара вызывает метод addProduct у корзины
    @Test
    void addProduct_WhenProductExists_ShouldCallProductBasketAddProduct() {
        // Arrange
        UUID existingId = UUID.randomUUID();
        Product product = new SimpleProduct(existingId, "Тестовый товар", 100);
        when(mockStorageService.getProductById(existingId)).thenReturn(Optional.of(product));

        // Act
        basketService.addProduct(existingId);

        // Assert
        verify(mockStorageService, times(1)).getProductById(existingId);
        verify(mockProductBasket, times(1)).addProduct(existingId);
    }

    // Сценарий 3: getUserBasket возвращает пустую корзину, если ProductBasket пуст
    @Test
    void getUserBasket_WhenBasketIsEmpty_ShouldReturnEmptyBasket() {
        // Arrange
        when(mockProductBasket.getBasket()).thenReturn(Collections.emptyMap());

        // Act
        UserBasket userBasket = basketService.getUserBasket();

        // Assert
        assertNotNull(userBasket);
        assertTrue(userBasket.getItems().isEmpty());
        assertEquals(0, userBasket.getTotal());

        verify(mockProductBasket, times(1)).getBasket();
        verify(mockStorageService, never()).getProductById(any());
    }

    // Сценарий 4: getUserBasket возвращает подходящую корзину, если в ProductBasket есть товары
    @Test
    void getUserBasket_WhenBasketHasProducts_ShouldReturnCorrectUserBasket() {
        // Arrange
        UUID productId1 = UUID.randomUUID();
        UUID productId2 = UUID.randomUUID();

        Map<UUID, Integer> basketMap = new HashMap<>();
        basketMap.put(productId1, 2);
        basketMap.put(productId2, 1);

        Product product1 = new SimpleProduct(productId1, "Товар 1", 100);
        Product product2 = new SimpleProduct(productId2, "Товар 2", 200);

        when(mockProductBasket.getBasket()).thenReturn(basketMap);
        when(mockStorageService.getProductById(productId1)).thenReturn(Optional.of(product1));
        when(mockStorageService.getProductById(productId2)).thenReturn(Optional.of(product2));

        // Act
        UserBasket userBasket = basketService.getUserBasket();

        // Assert
        assertNotNull(userBasket);
        assertEquals(2, userBasket.getItems().size());

        // Проверяем общую стоимость: (100*2) + (200*1) = 400
        assertEquals(400, userBasket.getTotal());

        // Проверяем, что товары правильные
        List<BasketItem> items = userBasket.getItems();
        assertTrue(items.stream().anyMatch(item ->
                item.getProduct().getProductName().equals("Товар 1") && item.getQuantity() == 2));
        assertTrue(items.stream().anyMatch(item ->
                item.getProduct().getProductName().equals("Товар 2") && item.getQuantity() == 1));

        verify(mockProductBasket, times(1)).getBasket();
        verify(mockStorageService, times(1)).getProductById(productId1);
        verify(mockStorageService, times(1)).getProductById(productId2);
    }

    // Сценарий 5: Если продукт из корзины пропал из StorageService (редкий случай)
    @Test
    void getUserBasket_WhenProductMissingFromStorage_ShouldThrowIllegalStateException() {
        // Arrange
        UUID productId = UUID.randomUUID();

        Map<UUID, Integer> basketMap = new HashMap<>();
        basketMap.put(productId, 1);

        when(mockProductBasket.getBasket()).thenReturn(basketMap);
        when(mockStorageService.getProductById(productId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            basketService.getUserBasket();
        });

        verify(mockProductBasket, times(1)).getBasket();
        verify(mockStorageService, times(1)).getProductById(productId);
    }
}
