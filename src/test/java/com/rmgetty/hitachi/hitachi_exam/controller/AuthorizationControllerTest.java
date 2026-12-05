package com.rmgetty.hitachi.hitachi_exam.controller;

import com.rmgetty.hitachi.hitachi_exam.dto.request.AuthRequest;
import com.rmgetty.hitachi.hitachi_exam.dto.response.AuthResponse;
import com.rmgetty.hitachi.hitachi_exam.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorizationControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    private AuthorizationController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthorizationController(authenticationManager, jwtService);
    }

    @Test
    void loginReturnsBearerToken() {
        AuthRequest request = new AuthRequest("admin", "admin123");
        UserDetails userDetails = User.withUsername("admin")
                .password("encoded")
                .roles("USER")
                .build();

        when(authenticationManager.authenticate(argThat(token ->
                token instanceof UsernamePasswordAuthenticationToken
                        && "admin".equals(token.getPrincipal())
                        && "admin123".equals(token.getCredentials()))))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("generated-token");

        ResponseEntity<AuthResponse> result = controller.login(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().accessToken()).isEqualTo("generated-token");
        assertThat(result.getBody().tokenType()).isEqualTo("Bearer");
        verify(authenticationManager).authenticate(argThat(token ->
                "admin".equals(token.getPrincipal())
                        && "admin123".equals(token.getCredentials())));
        verify(jwtService).generateToken(userDetails);
    }
}
