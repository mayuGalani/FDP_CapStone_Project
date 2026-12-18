package com.example.ebookstore.service;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.model.*;
import com.example.ebookstore.repo.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderService {
    /** One point is earned for every 10 currency units actually paid. */
    private static final BigDecimal POINT_EARN_UNIT = BigDecimal.TEN;

    private final OrderRepository orders;
    private final CartItemRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    private final AddressRepository addresses;
    private final Clock clock;

    public OrderService(OrderRepository orders, CartItemRepository carts, ProductRepository products,
                        UserRepository users, AddressRepository addresses, Clock clock) {
        this.orders = orders;
        this.carts = carts;
        this.products = products;
        this.users = users;
        this.addresses = addresses;
        this.clock = clock;
    }

    public OrderResponse checkout(Long userId, CheckoutRequest req) {
        if (!luhnValid(req.cardNumber())) {
            throw ApiException.badRequest("Invalid card number");
        }
        // Lock order is always user -> products, so concurrent checkouts/cancels cannot deadlock.
        AppUser user = users.findByIdForUpdate(userId).orElseThrow(() -> ApiException.notFound("User"));
        List<CartItem> cart = carts.findByUserIdOrderById(userId);
        if (cart.isEmpty()) {
            throw ApiException.badRequest("Cart is empty");
        }
        Address address = addresses.findByIdAndUserId(req.addressId(), userId)
                .orElseThrow(() -> ApiException.notFound("Address"));

        Map<Long, Product> locked = products
                .findAllByIdForUpdate(cart.stream().map(c -> c.getProduct().getId()).toList()).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        CustomerOrder order = new CustomerOrder();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem c : cart) {
            Product p = locked.get(c.getProduct().getId());
            if (c.getQuantity() > p.getStock()) {
                throw ApiException.conflict("Not enough stock for '" + p.getTitle() + "'");
            }
            p.setStock(p.getStock() - c.getQuantity());
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(c.getQuantity());
            oi.setUnitPrice(p.getPrice());
            order.getItems().add(oi);
            subtotal = subtotal.add(p.getPrice().multiply(BigDecimal.valueOf(c.getQuantity())));
        }

        int redeem = req.redeemPoints();
        if (redeem > user.getGiftPoints()) {
            throw ApiException.badRequest("Not enough gift points");
        }
        if (BigDecimal.valueOf(redeem).compareTo(subtotal) > 0) {
            throw ApiException.badRequest("Cannot redeem more points than the order total");
        }
        BigDecimal totalPaid = subtotal.subtract(BigDecimal.valueOf(redeem));
        int earned = totalPaid.divideToIntegralValue(POINT_EARN_UNIT).intValueExact();

        order.setUser(user);
        order.setShippingAddress(formatAddress(address));
        order.setStatus(OrderStatus.CONFIRMED);
        order.setSubtotal(subtotal);
        order.setPointsRedeemed(redeem);
        order.setPointsEarned(earned);
        order.setTotalPaid(totalPaid);
        order.setPaymentMethod(req.paymentMethod());
        order.setCardLast4(req.cardNumber().substring(req.cardNumber().length() - 4));
        order.setCreatedAt(clock.instant());

        user.setGiftPoints(user.getGiftPoints() - redeem + earned);
        orders.save(order);
        carts.deleteByUserId(userId);
        return Mappers.order(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> history(Long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId).stream().map(Mappers::order).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long userId, Long orderId) {
        return Mappers.order(orders.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ApiException.notFound("Order")));
    }

    /** Cancels within 48 hours of purchase; restores stock and reverses the points movement. */
    public OrderResponse cancel(Long userId, Long orderId) {
        AppUser user = users.findByIdForUpdate(userId).orElseThrow(() -> ApiException.notFound("User"));
        CustomerOrder order = orders.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ApiException.notFound("Order"));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw ApiException.conflict("Order is already cancelled");
        }
        Instant deadline = order.getCreatedAt().plus(Mappers.CANCEL_WINDOW);
        if (clock.instant().isAfter(deadline)) {
            throw ApiException.conflict("Orders can only be cancelled within 48 hours of purchase");
        }

        Map<Long, Product> locked = products
                .findAllByIdForUpdate(order.getItems().stream().map(i -> i.getProduct().getId()).toList()).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        for (OrderItem i : order.getItems()) {
            Product p = locked.get(i.getProduct().getId());
            p.setStock(p.getStock() + i.getQuantity());
        }
        user.setGiftPoints(Math.max(0, user.getGiftPoints() + order.getPointsRedeemed() - order.getPointsEarned()));
        order.setStatus(OrderStatus.CANCELLED);
        return Mappers.order(order);
    }

    private static String formatAddress(Address a) {
        return a.getLine1() + ", " + a.getCity() + ", " + a.getPostalCode() + ", " + a.getCountry();
    }

    /** Basic card-number sanity check; no card data other than the last four digits is retained. */
    static boolean luhnValid(String number) {
        int sum = 0;
        boolean dbl = false;
        for (int i = number.length() - 1; i >= 0; i--) {
            int d = number.charAt(i) - '0';
            if (dbl) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            sum += d;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }
}
