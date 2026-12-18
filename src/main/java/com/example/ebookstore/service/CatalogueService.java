package com.example.ebookstore.service;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.model.Product;
import com.example.ebookstore.repo.BrandRepository;
import com.example.ebookstore.repo.CategoryRepository;
import com.example.ebookstore.repo.OrderRepository;
import com.example.ebookstore.repo.ProductRepository;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogueService {
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ProductRepository products;
    private final OrderRepository orders;
    private final Clock clock;

    public CatalogueService(CategoryRepository categories, BrandRepository brands,
                            ProductRepository products, OrderRepository orders, Clock clock) {
        this.categories = categories;
        this.brands = brands;
        this.products = products;
        this.orders = orders;
        this.clock = clock;
    }

    public List<CategoryResponse> categories() {
        return categories.findAll().stream().map(c -> new CategoryResponse(c.getId(), c.getName())).toList();
    }

    public List<BrandResponse> brands() {
        return brands.findAll().stream().map(b -> new BrandResponse(b.getId(), b.getName())).toList();
    }

    public List<ProductResponse> search(Long categoryId, Long brandId) {
        return products.search(categoryId, brandId).stream().map(p -> Mappers.product(p, clock)).toList();
    }

    public ProductResponse get(Long id) {
        return Mappers.product(find(id), clock);
    }

    /** Other products from the same category. */
    public List<ProductResponse> related(Long id) {
        Product p = find(id);
        return products.findTop5ByCategoryIdAndIdNotOrderByTitle(p.getCategory().getId(), p.getId()).stream()
                .map(x -> Mappers.product(x, clock)).toList();
    }

    /** "Buy again": products the user has bought in non-cancelled orders, most recent first. */
    public List<ProductResponse> buyAgain(Long userId) {
        return orders.findPurchasedProducts(userId).stream().map(p -> Mappers.product(p, clock)).toList();
    }

    /** Unpurchased products from the categories the user has bought from. */
    public List<ProductResponse> recommendations(Long userId) {
        List<Product> purchased = orders.findPurchasedProducts(userId);
        if (purchased.isEmpty()) {
            return List.of();
        }
        Set<Long> categoryIds = purchased.stream().map(p -> p.getCategory().getId()).collect(Collectors.toSet());
        Set<Long> excluded = purchased.stream().map(Product::getId).collect(Collectors.toSet());
        return products.findByCategoriesExcluding(categoryIds, excluded).stream()
                .limit(10).map(p -> Mappers.product(p, clock)).toList();
    }

    private Product find(Long id) {
        return products.findById(id).orElseThrow(() -> ApiException.notFound("Product"));
    }
}
