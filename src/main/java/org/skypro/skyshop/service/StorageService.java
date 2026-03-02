package org.skypro.skyshop.service;

import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.DiscountedProduct;
import org.skypro.skyshop.model.product.FixPriceProduct;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.SimpleProduct;
import org.skypro.skyshop.model.search.Searchable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StorageService {
    private final Map<UUID, Product> products;
    private final Map<UUID, Article> articles;

    public StorageService() {
        this.products = new HashMap<>();
        this.articles = new HashMap<>();
        fillTestData();
    }

    private void fillTestData() {
        // Создаем тестовые продукты
        Product one = new SimpleProduct(UUID.randomUUID(), "Простой товар", 100);
        Product two = new DiscountedProduct(UUID.randomUUID(), "Товар со скидкой", 200, 20);
        Product three = new FixPriceProduct(UUID.randomUUID(), "Товар с фиксированной ценой");
        Product four = new DiscountedProduct(UUID.randomUUID(), "Товар со скидкой", 400, 30);
        Product five = new SimpleProduct(UUID.randomUUID(), "Простой товар", 500);
        Product six = new SimpleProduct(UUID.randomUUID(), "Six", 600);

        // Добавляем продукты в мапу
        products.put(one.getId(), one);
        products.put(two.getId(), two);
        products.put(three.getId(), three);
        products.put(four.getId(), four);
        products.put(five.getId(), five);
        products.put(six.getId(), six);

        // Создаем статьи
        Article article1 = new Article(UUID.randomUUID(), "Статья о простых товарах",
                "Простые товары не имеют скидок и фиксированных цен.");
        Article article2 = new Article(UUID.randomUUID(), "Все о скидках",
                "Товары со скидкой помогают экономить деньги.");
        Article article3 = new Article(UUID.randomUUID(), "Фиксированные цены",
                "Товары с фиксированной ценой всегда стоят одинаково.");

        articles.put(article1.getId(), article1);
        articles.put(article2.getId(), article2);
        articles.put(article3.getId(), article3);
    }

        public Collection<Product> getAllProducts() {
            return products.values();
        }

        public Collection<Article> getAllArticles() {
            return articles.values();
        }

        public Collection<Searchable> getAllSearchables() {
            List<Searchable> all = new ArrayList<>();
            all.addAll(products.values());
            all.addAll(articles.values());
            return all;
        }

    public Optional<Product> getProductById(UUID id) {
        return Optional.ofNullable(products.get(id));
    }

}
