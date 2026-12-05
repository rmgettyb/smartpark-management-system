package com.rmgetty.hitachi.hitachi_exam.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "P31Cqb4dHIZCO25hqIVbkp4KCqbNfwOjB7xKgfzkDv0=");
        ReflectionTestUtils.setField(jwtService, "expiration", 3600000L);
    }

    @Test
    void generateTokenAndExtractUsername() {
        UserDetails user = User.withUsername("admin").password("encoded").roles("USER").build();
        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }

    @Test
    void isTokenValidReturnsFalseForDifferentUsername() {
        UserDetails tokenUser = User.withUsername("admin").password("encoded").roles("USER").build();
        UserDetails differentUser = User.withUsername("other").password("encoded").roles("USER").build();

        assertThat(jwtService.isTokenValid(jwtService.generateToken(tokenUser), differentUser)).isFalse();
    }

    @Test
    void isTokenValidReturnsFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1000L);
        UserDetails user = User.withUsername("admin").password("encoded").roles("USER").build();
        String token = jwtService.generateToken(user);

        assertThat(jwtService.isTokenValid(token, user)).isFalse();
    }

    @Test
    void invalidTokenIsRejected() {
        assertThatThrownBy(() -> jwtService.extractUsername("not-a-jwt"))
                .isInstanceOf(RuntimeException.class);
    }
}
