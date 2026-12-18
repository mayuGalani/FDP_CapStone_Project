package com.example.ebookstore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.ebookstore.dto.Dtos.CheckoutRequest;
import com.example.ebookstore.dto.Dtos.OrderResponse;
import com.example.ebookstore.model.*;
import com.example.ebookstore.repo.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {
    private static final String VALID_CARD = "4111111111111111";
    private static final Instant NOW = Instant.parse("2026-01-10T10:00:00Z");

    private final OrderRepository orders = mock(OrderRepository.class);
    private final CartItemRepository carts = mock(CartItemRepository.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final AddressRepository addresses = mock(AddressRepository.class);

    private OrderService service;
    private AppUser user;
    private Product product;

    @BeforeEach
    void setUp() {
        service = new OrderService(orders, carts, products, users, addresses, Clock.fixed(NOW, ZoneOffset.UTC));

        user = new AppUser();
        user.setGiftPoints(50);
        when(users.findByIdForUpdate(1L)).thenReturn(Optional.of(user));

        Category category = new Category("Fiction");
        Brand brand = new Brand("Penguin");
        product = new Product();
        product.setTitle("Book");
        product.setAuthor("Author");
        product.setPrice(new BigDecimal("25.00"));
        product.setStock(5);
        product.setCategory(category);
        product.setBrand(brand);

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(2);
        when(carts.findByUserIdOrderById(1L)).thenReturn(List.of(item));
        when(products.findAllByIdForUpdate(any())).thenReturn(List.of(product));

        Address address = new Address();
        address.setLine1("1 Main St");
        address.setCity("Pune");
        address.setPostalCode("411001");
        address.setCountry("IN");
        when(addresses.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(address));
        when(orders.save(any(CustomerOrder.class))).thenAnswer(i -> i.getArgument(0));
    }

    private CheckoutRequest request(String card, int points) {
        return new CheckoutRequest(10L, PaymentMethod.CREDIT_CARD, card, points);
    }

    @Test
    void checkoutReducesStockRedeemsPointsAndKeepsOnlyLast4() {
        OrderResponse r = service.checkout(1L, request(VALID_CARD, 10));

        assertThat(r.subtotal()).isEqualByComparingTo("50.00");
        assertThat(r.totalPaid()).isEqualByComparingTo("40.00");
        assertThat(r.pointsRedeemed()).isEqualTo(10);
        assertThat(r.pointsEarned()).isEqualTo(4);
        assertThat(r.cardLast4()).isEqualTo("1111");
        assertThat(r.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(product.getStock()).isEqualTo(3);
        assertThat(user.getGiftPoints()).isEqualTo(50 - 10 + 4);
    }

    @Test
    void checkoutRejectsInvalidCardNumber() {
        assertThatThrownBy(() -> service.checkout(1L, request("4111111111111112", 0)))
                .isInstanceOf(ApiException.class);
        assertThat(product.getStock()).isEqualTo(5);
    }

    @Test
    void checkoutRejectsMorePointsThanOwned() {
        assertThatThrownBy(() -> service.checkout(1L, request(VALID_CARD, 51)))
                .isInstanceOf(ApiException.class).hasMessage("Not enough gift points");
    }

    @Test
    void checkoutRejectsInsufficientStock() {
        product.setStock(1);
        assertThatThrownBy(() -> service.checkout(1L, request(VALID_CARD, 0)))
                .isInstanceOf(ApiException.class).hasMessageContaining("Not enough stock");
    }

    private CustomerOrder confirmedOrderCreatedAt(Instant createdAt) {
        OrderItem oi = new OrderItem();
        oi.setProduct(product);
        oi.setQuantity(2);
        CustomerOrder o = new CustomerOrder();
        o.setStatus(OrderStatus.CONFIRMED);
        o.setCreatedAt(createdAt);
        o.setPointsRedeemed(10);
        o.setPointsEarned(4);
        o.setShippingAddress("x");
        o.setSubtotal(new BigDecimal("50.00"));
        o.setTotalPaid(new BigDecimal("40.00"));
        o.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        o.setCardLast4("1111");
        o.getItems().add(oi);
        oi.setOrder(o);
        when(orders.findByIdAndUserId(7L, 1L)).thenReturn(Optional.of(o));
        return o;
    }

    @Test
    void cancelWithin48HoursRestoresStockAndPoints() {
        CustomerOrder o = confirmedOrderCreatedAt(NOW.minusSeconds(47 * 3600));

        service.cancel(1L, 7L);

        assertThat(o.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(product.getStock()).isEqualTo(7);
        assertThat(user.getGiftPoints()).isEqualTo(50 + 10 - 4);
    }

    @Test
    void cancelAfter48HoursIsRejected() {
        CustomerOrder o = confirmedOrderCreatedAt(NOW.minusSeconds(49 * 3600));

        assertThatThrownBy(() -> service.cancel(1L, 7L)).isInstanceOf(ApiException.class);
        assertThat(o.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(product.getStock()).isEqualTo(5);
    }

    @Test
    void cancelTwiceIsRejected() {
        CustomerOrder o = confirmedOrderCreatedAt(NOW.minusSeconds(3600));
        o.setStatus(OrderStatus.CANCELLED);

        assertThatThrownBy(() -> service.cancel(1L, 7L)).isInstanceOf(ApiException.class);
        assertThat(product.getStock()).isEqualTo(5);
    }
}
