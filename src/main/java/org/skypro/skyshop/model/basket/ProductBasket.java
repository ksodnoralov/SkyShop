package org.skypro.skyshop.model.basket;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@SessionScope
public class ProductBasket {
    private final Map<UUID, Integer> basket = new HashMap<>();

    public void addProduct(UUID id) {
        // Увеличиваем количество на 1, если товар уже есть, или добавляем с 1
        basket.computeIfAbsent(id, k -> 0);
        basket.put(id, basket.get(id) + 1);
    }

    public Map<UUID, Integer> getBasket() {
        // Возвращаем неизменяемую мапу для защиты
        return Collections.unmodifiableMap(basket);
    }
}
