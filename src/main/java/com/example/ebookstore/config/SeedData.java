package com.example.ebookstore.config;

import com.example.ebookstore.model.Brand;
import com.example.ebookstore.model.Category;
import com.example.ebookstore.model.Product;
import com.example.ebookstore.repo.BrandRepository;
import com.example.ebookstore.repo.CategoryRepository;
import com.example.ebookstore.repo.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Loads sample catalogue data on first start (only when there are no products). */
@Component
public class SeedData implements ApplicationRunner {
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ProductRepository products;

    public SeedData(CategoryRepository categories, BrandRepository brands, ProductRepository products) {
        this.categories = categories;
        this.brands = brands;
        this.products = products;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (products.count() > 0) {
            return;
        }
        Category fiction = categories.save(new Category("Fiction"));
        Category tech = categories.save(new Category("Technology"));
        Category history = categories.save(new Category("History"));
        Brand penguin = brands.save(new Brand("Penguin"));
        Brand oreilly = brands.save(new Brand("O'Reilly"));
        Brand harper = brands.save(new Brand("HarperCollins"));

        add("The Silent Harbor", "A. Rivers", "A mystery set in a fishing town.", "12.99", 40, 3, fiction, penguin);
        add("Midnight Orchard", "L. Moreno", "A family saga across three generations.", "14.50", 25, 4, fiction, harper);
        add("Distant Shores", "K. Tan", "Two strangers, one long voyage.", "11.00", 30, 2, fiction, penguin);
        add("Designing Data Systems", "M. Kleppe", "Principles of reliable, scalable systems.", "49.99", 15, 5, tech, oreilly);
        add("Java in Practice", "S. Patel", "Modern Java for working engineers.", "39.90", 20, 5, tech, oreilly);
        add("Cloud Native Basics", "R. Okafor", "Containers, orchestration and delivery.", "34.00", 18, 4, tech, oreilly);
        add("Empires of the Silk Road", "D. Chen", "Trade and power across Eurasia.", "22.75", 12, 6, history, harper);
        add("The Long Century", "P. Alvarez", "Europe from 1815 to 1914.", "27.00", 10, 6, history, penguin);
    }

    private void add(String title, String author, String description, String price, int stock,
                     int deliveryDays, Category category, Brand brand) {
        Product p = new Product();
        p.setTitle(title);
        p.setAuthor(author);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setStock(stock);
        p.setDeliveryDays(deliveryDays);
        p.setCategory(category);
        p.setBrand(brand);
        products.save(p);
    }
}
