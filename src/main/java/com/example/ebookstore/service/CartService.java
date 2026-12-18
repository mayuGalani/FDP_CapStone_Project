package com.example.ebookstore.service;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.model.CartItem;
import com.example.ebookstore.repo.CartItemRepository;
import com.example.ebookstore.repo.ProductRepository;
import com.example.ebookstore.repo.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {
    private final CartItemRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    private final Clock clock;

    public CartService(CartItemRepository carts, ProductRepository products, UserRepository users, Clock clock) {
        this.carts = carts;
        this.products = products;
        this.users = users;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public CartResponse get(Long userId) {
        return toResponse(carts.findByUserIdOrderById(userId));
    }

    /** Adds the product, or increases the quantity if it is already in the cart. */
    public CartResponse add(Long userId, CartAddRequest req) {
        var product = products.findById(req.productId()).orElseThrow(() -> ApiException.notFound("Product"));
        CartItem item = carts.findByUserIdAndProductId(userId, product.getId()).orElseGet(() -> {
            CartItem c = new CartItem();
            c.setUser(users.getReferenceById(userId));
            c.setProduct(product);
            return c;
        });
        int quantity = item.getQuantity() + req.quantity();
        if (quantity > product.getStock()) {
            throw ApiException.conflict("Not enough stock");
        }
        item.setQuantity(quantity);
        carts.save(item);
        return toResponse(carts.findByUserIdOrderById(userId));
    }

    public CartResponse update(Long userId, Long productId, CartUpdateRequest req) {
        CartItem item = carts.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> ApiException.notFound("Cart item"));
        if (req.quantity() > item.getProduct().getStock()) {
            throw ApiException.conflict("Not enough stock");
        }
        item.setQuantity(req.quantity());
        return toResponse(carts.findByUserIdOrderById(userId));
    }

    public CartResponse remove(Long userId, Long productId) {
        carts.findByUserIdAndProductId(userId, productId).ifPresent(carts::delete);
        carts.flush();
        return toResponse(carts.findByUserIdOrderById(userId));
    }

    private CartResponse toResponse(List<CartItem> items) {
        var lines = items.stream().map(i -> {
            var p = i.getProduct();
            BigDecimal total = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            return new CartLine(p.getId(), p.getTitle(), p.getPrice(), i.getQuantity(), total,
                    Mappers.deliveryDate(p, clock));
        }).toList();
        BigDecimal subtotal = lines.stream().map(CartLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(lines, subtotal);
    }
}
