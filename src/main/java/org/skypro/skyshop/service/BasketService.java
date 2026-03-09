package org.skypro.skyshop.service;

import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BasketService {
    private final ProductBasket productBasket;
    private final StorageService storageService;

    public BasketService(ProductBasket productBasket, StorageService storageService) {
        this.productBasket = productBasket;
        this.storageService = storageService;
    }

    public void addProduct(UUID id) {
        // Проверяем, существует ли продукт с таким ID
        Product product = storageService.getProductById(id)
                .orElseThrow(() -> new NoSuchProductException("Продукт с id " + id + " не найден"));

        // Добавляем продукт в корзину
        productBasket.addProduct(id);
    }

    public UserBasket getUserBasket() {
        // Получаем текущую корзину
        Map<UUID, Integer> basket = productBasket.getBasket();

        // Преобразуем мапу в список BasketItem
        List<BasketItem> items = basket.entrySet().stream()
                .map(entry -> {
                    UUID productId = entry.getKey();
                    int quantity = entry.getValue();

                    // Получаем продукт из хранилища
                    Product product = storageService.getProductById(productId)
                            .orElseThrow(() -> new IllegalStateException("Продукт с id " + productId + " не найден в хранилище"));

                    return new BasketItem(product, quantity);
                })
                .collect(Collectors.toList());

        return new UserBasket(items);
    }

}
