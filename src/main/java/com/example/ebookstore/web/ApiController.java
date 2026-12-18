package com.example.ebookstore.web;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final AuthService auth;
    private final CatalogueService catalogue;
    private final CartService cart;
    private final AddressService addresses;
    private final OrderService orders;

    public ApiController(AuthService auth, CatalogueService catalogue, CartService cart,
                         AddressService addresses, OrderService orders) {
        this.auth = auth;
        this.catalogue = catalogue;
        this.cart = cart;
        this.addresses = addresses;
        this.orders = orders;
    }

    private static Long uid(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }

    // ---- auth ----
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest req) { return auth.register(req); }

    @PostMapping("/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) { return auth.login(req); }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) { return auth.me(uid(jwt)); }

    // ---- catalogue ----
    @GetMapping("/categories")
    public List<CategoryResponse> categories() { return catalogue.categories(); }

    @GetMapping("/brands")
    public List<BrandResponse> brands() { return catalogue.brands(); }

    @GetMapping("/products")
    public List<ProductResponse> products(@RequestParam(required = false) Long categoryId,
                                          @RequestParam(required = false) Long brandId) {
        return catalogue.search(categoryId, brandId);
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Long id) { return catalogue.get(id); }

    @GetMapping("/products/{id}/related")
    public List<ProductResponse> related(@PathVariable Long id) { return catalogue.related(id); }

    @GetMapping("/me/buy-again")
    public List<ProductResponse> buyAgain(@AuthenticationPrincipal Jwt jwt) { return catalogue.buyAgain(uid(jwt)); }

    @GetMapping("/me/recommendations")
    public List<ProductResponse> recommendations(@AuthenticationPrincipal Jwt jwt) {
        return catalogue.recommendations(uid(jwt));
    }

    // ---- cart ----
    @GetMapping("/cart")
    public CartResponse cart(@AuthenticationPrincipal Jwt jwt) { return cart.get(uid(jwt)); }

    @PostMapping("/cart/items")
    public CartResponse addToCart(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CartAddRequest req) {
        return cart.add(uid(jwt), req);
    }

    @PutMapping("/cart/items/{productId}")
    public CartResponse updateCart(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId,
                                   @Valid @RequestBody CartUpdateRequest req) {
        return cart.update(uid(jwt), productId, req);
    }

    @DeleteMapping("/cart/items/{productId}")
    public CartResponse removeFromCart(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId) {
        return cart.remove(uid(jwt), productId);
    }

    // ---- addresses ----
    @GetMapping("/addresses")
    public List<AddressResponse> addresses(@AuthenticationPrincipal Jwt jwt) { return addresses.list(uid(jwt)); }

    @PostMapping("/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse addAddress(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddressRequest req) {
        return addresses.create(uid(jwt), req);
    }

    @DeleteMapping("/addresses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        addresses.delete(uid(jwt), id);
    }

    // ---- orders ----
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CheckoutRequest req) {
        return orders.checkout(uid(jwt), req);
    }

    @GetMapping("/orders")
    public List<OrderResponse> orderHistory(@AuthenticationPrincipal Jwt jwt) { return orders.history(uid(jwt)); }

    @GetMapping("/orders/{id}")
    public OrderResponse order(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return orders.get(uid(jwt), id);
    }

    @PostMapping("/orders/{id}/cancel")
    public OrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return orders.cancel(uid(jwt), id);
    }
}
