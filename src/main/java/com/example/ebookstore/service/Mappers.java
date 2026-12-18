package com.example.ebookstore.service;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.model.*;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;

/** Entity to DTO conversion. Callers must be inside a transaction (lazy associations). */
final class Mappers {
    static final Duration CANCEL_WINDOW = Duration.ofHours(48);

    private Mappers() {}

    static ProductResponse product(Product p, Clock clock) {
        return new ProductResponse(p.getId(), p.getTitle(), p.getAuthor(), p.getDescription(),
                p.getPrice(), p.getStock(),
                new CategoryResponse(p.getCategory().getId(), p.getCategory().getName()),
                new BrandResponse(p.getBrand().getId(), p.getBrand().getName()),
                deliveryDate(p, clock));
    }

    static LocalDate deliveryDate(Product p, Clock clock) {
        return LocalDate.now(clock).plusDays(p.getDeliveryDays());
    }

    static AddressResponse address(Address a) {
        return new AddressResponse(a.getId(), a.getLine1(), a.getCity(), a.getPostalCode(), a.getCountry());
    }

    static OrderResponse order(CustomerOrder o) {
        var items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProduct().getId(), i.getProduct().getTitle(),
                        i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(o.getId(), o.getStatus(), o.getCreatedAt(),
                o.getCreatedAt().plus(CANCEL_WINDOW), o.getShippingAddress(), o.getSubtotal(),
                o.getPointsRedeemed(), o.getPointsEarned(), o.getTotalPaid(), o.getPaymentMethod(),
                o.getCardLast4(), items);
    }
}
