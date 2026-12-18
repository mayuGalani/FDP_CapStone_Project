package com.example.ebookstore.dto;

import com.example.ebookstore.model.OrderStatus;
import com.example.ebookstore.model.PaymentMethod;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Request/response payloads. */
public final class Dtos {
    private Dtos() {}

    // ---- auth ----
    public record RegisterRequest(
            @NotBlank @Email @Size(max = 254) String email,
            // 72 bytes is the BCrypt input limit.
            @NotBlank @Size(min = 12, max = 72) String password,
            @NotBlank @Size(max = 100) String name) {
        @Override public String toString() { return "RegisterRequest[email=" + email + "]"; }
    }

    public record LoginRequest(
            @NotBlank @Size(max = 254) String email,
            @NotBlank @Size(max = 72) String password) {
        @Override public String toString() { return "LoginRequest[email=" + email + "]"; }
    }

    public record TokenResponse(String token, long expiresInSeconds) {}

    public record UserResponse(Long id, String email, String name, int giftPoints) {}

    // ---- catalogue ----
    public record CategoryResponse(Long id, String name) {}

    public record BrandResponse(Long id, String name) {}

    public record ProductResponse(Long id, String title, String author, String description,
                                  BigDecimal price, int stock, CategoryResponse category,
                                  BrandResponse brand, LocalDate tentativeDeliveryDate) {}

    // ---- cart ----
    public record CartAddRequest(
            @NotNull Long productId,
            @Min(1) @Max(100) int quantity) {}

    public record CartUpdateRequest(@Min(1) @Max(100) int quantity) {}

    public record CartLine(Long productId, String title, BigDecimal unitPrice, int quantity,
                           BigDecimal lineTotal, LocalDate tentativeDeliveryDate) {}

    public record CartResponse(List<CartLine> lines, BigDecimal subtotal) {}

    // ---- addresses ----
    public record AddressRequest(
            @NotBlank @Size(max = 200) String line1,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 20) String postalCode,
            @NotBlank @Size(max = 100) String country) {}

    public record AddressResponse(Long id, String line1, String city, String postalCode, String country) {}

    // ---- orders ----
    public record CheckoutRequest(
            @NotNull Long addressId,
            @NotNull PaymentMethod paymentMethod,
            @NotBlank @Pattern(regexp = "\\d{13,19}") String cardNumber,
            @Min(0) int redeemPoints) {
        /** Never print the card number. */
        @Override public String toString() { return "CheckoutRequest[addressId=" + addressId + "]"; }
    }

    public record OrderItemResponse(Long productId, String title, int quantity, BigDecimal unitPrice) {}

    public record OrderResponse(Long id, OrderStatus status, Instant createdAt, Instant cancellableUntil,
                                String shippingAddress, BigDecimal subtotal, int pointsRedeemed,
                                int pointsEarned, BigDecimal totalPaid, PaymentMethod paymentMethod,
                                String cardLast4, List<OrderItemResponse> items) {}

    // ---- errors ----
    public record ErrorResponse(String error) {}
}
