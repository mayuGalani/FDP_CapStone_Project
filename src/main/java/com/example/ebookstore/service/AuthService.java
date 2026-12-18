package com.example.ebookstore.service;

import com.example.ebookstore.dto.Dtos.*;
import com.example.ebookstore.model.AppUser;
import com.example.ebookstore.repo.UserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final Duration ttl;
    /** Verified against when the email is unknown, so response time does not reveal valid emails. */
    private final String dummyHash;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtEncoder jwtEncoder, Clock clock,
                       @Value("${app.jwt.ttl-minutes}") long ttlMinutes) {
        this.users = users;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.ttl = Duration.ofMinutes(ttlMinutes);
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setName(req.name().trim());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setGiftPoints(0);
        u = users.save(u);
        return new UserResponse(u.getId(), u.getEmail(), u.getName(), u.getGiftPoints());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        var user = users.findByEmail(req.email().trim().toLowerCase());
        boolean ok = encoder.matches(req.password(), user.map(AppUser::getPasswordHash).orElse(dummyHash));
        if (user.isEmpty() || !ok) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.valueOf(user.get().getId()))
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, ttl.toSeconds());
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        AppUser u = users.findById(userId).orElseThrow(() -> ApiException.notFound("User"));
        return new UserResponse(u.getId(), u.getEmail(), u.getName(), u.getGiftPoints());
    }
}
